package com.automation.voice.interpreter.parser;

import com.automation.voice.composite.CompositeCommandExpression;
import com.automation.voice.composite.SceneExpression;
import com.automation.voice.interpreter.CommandExpression;
import com.automation.voice.interpreter.DeviceCommandExpression;
import com.automation.voice.interpreter.InterpretationException;
import com.automation.voice.model.Action;
import com.automation.voice.model.Device;
import com.automation.voice.model.DeviceType;
import com.automation.voice.model.Scene;
import com.automation.voice.repository.CommandHistoryRepository;
import com.automation.voice.repository.DeviceRepository;
import com.automation.voice.repository.SceneRepository;
import com.automation.voice.visitor.CommandValidationVisitor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Builds the Interpreter pattern's abstract syntax tree from a sentence. (GoF leaves parsing
 * outside the pattern itself.)
 *
 * <p>Grammar, informally:
 * <pre>
 * utterance := scene | clause ( ("," | "and" | "then") clause )*
 * clause    := [action] [device-phrase] [number]
 * device    := room-name [light-word] | "all" light-words | "everything"
 *            | device-word | pronoun ("it", "them")
 * </pre>
 *
 * <p>Missing parts are filled in from context, so people can talk naturally:
 * <ul>
 *   <li>missing action: taken from the previous clause ("turn on the kitchen light <i>and the fan</i>")</li>
 *   <li>missing value: taken from a later clause ("set the bedroom <i>and kitchen lights to 40</i>")</li>
 *   <li>missing device: implied by the words ("make it <i>warmer</i>" means the thermostat), then the
 *       previous clause, then the shared command history ("turn <i>it</i> off")</li>
 * </ul>
 */
@Component
public class CommandParser {

    private static final double EXPLICIT = 0.95;
    private static final double ROOM_ONLY = 0.85;
    private static final double IMPLIED = 0.85;
    private static final double GROUP = 0.9;
    private static final double FROM_CONTEXT = 0.75;
    private static final double RECENT_LIGHT = 0.7;
    private static final double DEFAULT_LIGHT = 0.6;
    private static final double INHERITED_ACTION_FACTOR = 0.95;
    private static final double ACTION_FROM_NUMBER_FACTOR = 0.9;

    private static final String NOT_UNDERSTOOD = "I didn't understand that. I can control the lights, thermostat, "
            + "fan and door lock. Try 'turn on the living room light', 'set the thermostat to 72' or 'good night'.";

    private final DeviceRepository devices;
    private final SceneRepository scenes;
    private final CommandHistoryRepository history;

    public CommandParser(DeviceRepository devices, SceneRepository scenes, CommandHistoryRepository history) {
        this.devices = devices;
        this.scenes = scenes;
        this.history = history;
    }

    /**
     * Parses a sentence into an expression tree.
     *
     * @throws InterpretationException with a user-facing message if nothing sensible can be built
     */
    public ParseResult parse(String rawText) {
        String text = Lexicon.normalize(rawText);
        List<String> allTokens = Lexicon.tokens(text);
        if (allTokens.isEmpty()) {
            throw new InterpretationException("Please say or type a command.");
        }

        Optional<Scene> scene = scenes.findByUtterance(text);
        if (scene.isPresent()) {
            return new ParseResult(new SceneExpression(scene.get()), List.of());
        }

        if (SmallTalk.isInformationQuestion(allTokens)) {
            throw new InterpretationException(SmallTalk.HELP);
        }

        try {
            return parseClauses(text);
        } catch (InterpretationException e) {
            throw SmallTalk.replyTo(rawText, allTokens).map(InterpretationException::new).orElse(e);
        }
    }

    private ParseResult parseClauses(String text) {
        List<Clause> clauses = new ArrayList<>();
        for (String part : Lexicon.splitClauses(text)) {
            Clause clause = readClause(part);
            if (clause.isMeaningful()) {
                clauses.add(clause);
            }
        }
        if (clauses.isEmpty()) {
            throw new InterpretationException(NOT_UNDERSTOOD);
        }
        fillMissingActionsAndValues(clauses);

        ParseState state = new ParseState();
        List<CommandExpression> parts = new ArrayList<>();
        for (Clause clause : clauses) {
            parts.add(buildExpression(clause, state));
        }
        CommandExpression root = parts.size() == 1 ? parts.get(0) : new CompositeCommandExpression("sequence", parts);
        return new ParseResult(root, state.alternatives);
    }

    private Clause readClause(String part) {
        List<String> tokens = Lexicon.tokens(part);
        Clause c = new Clause(tokens);
        c.action = Lexicon.detectAction(tokens);
        c.value = Lexicon.findNumber(tokens);
        c.types.addAll(Lexicon.mentionedDeviceTypes(tokens));
        c.impliedType = Lexicon.impliedDeviceType(tokens);
        c.rooms.addAll(Lexicon.mentionedRooms(tokens, devices.rooms()));
        c.pluralLight = Lexicon.containsAny(tokens, Lexicon.PLURAL_LIGHT_WORDS);
        c.all = Lexicon.containsAny(tokens, Lexicon.ALL_WORDS);
        c.everything = tokens.contains("everything")
                || (tokens.contains("all") && (tokens.contains("devices") || tokens.contains("things")));
        return c;
    }

    /** Actions carry forward to later clauses; target values carry back to earlier SET clauses. */
    private static void fillMissingActionsAndValues(List<Clause> clauses) {
        Action previous = null;
        for (Clause c : clauses) {
            if (c.action == null && previous != null) {
                c.action = previous;
                c.actionInherited = true;
            } else if (c.action == null && c.value != null) {
                c.action = Action.SET;
                c.actionFromNumber = true;
            }
            if (c.action != null) {
                previous = c.action;
            }
        }
        Integer later = null;
        for (int i = clauses.size() - 1; i >= 0; i--) {
            Clause c = clauses.get(i);
            if (c.value != null) {
                later = c.value;
            } else if (c.action == Action.SET && later != null) {
                c.value = later;
            }
        }
    }

    private CommandExpression buildExpression(Clause c, ParseState state) {
        Resolution target = resolveDevices(c, state);
        if (c.action == null) {
            throw new InterpretationException("What should I do with the " + names(target.devices())
                    + "? Try 'turn on', 'turn off', 'dim' or 'set to ...'.");
        }

        double factor = (c.actionInherited ? INHERITED_ACTION_FACTOR : 1.0)
                * (c.actionFromNumber ? ACTION_FROM_NUMBER_FACTOR : 1.0);

        List<CommandExpression> leaves = new ArrayList<>();
        List<Device> used = new ArrayList<>();
        for (Device device : target.devices()) {
            Action action = adaptToDevice(c.action, device.getType());
            boolean unsupported = device.accept(new CommandValidationVisitor(action, c.value)).isPresent();
            if (target.group() && unsupported) {
                continue; // "turn off everything" quietly skips the door lock
            }
            leaves.add(new DeviceCommandExpression(device.getName(), action, c.value, target.confidence() * factor));
            used.add(device);
        }
        if (leaves.isEmpty()) {
            throw new InterpretationException("None of those devices can " + c.action.verb() + ".");
        }

        if (target.guessedLight()) {
            Action action = adaptToDevice(c.action, DeviceType.LIGHT);
            devices.findByType(DeviceType.LIGHT).stream()
                    .filter(light -> !used.contains(light))
                    .forEach(light -> state.alternatives.add(action.toPhrase(light.getName(), c.value)));
        }
        state.lastMentioned = used;

        return leaves.size() == 1 ? leaves.get(0) : new CompositeCommandExpression(target.label(), leaves);
    }

    private Resolution resolveDevices(Clause c, ParseState state) {
        if (c.everything || (c.all && c.types.isEmpty() && c.rooms.isEmpty())) {
            return new Resolution(devices.findAll(), GROUP, true, false, "everything");
        }

        Set<DeviceType> types = c.types.isEmpty() ? EnumSet.noneOf(DeviceType.class) : EnumSet.copyOf(c.types);
        double confidence = EXPLICIT;
        if (types.isEmpty() && !c.rooms.isEmpty()) {
            types.add(DeviceType.LIGHT); // rooms only contain lights: "turn on the kitchen"
            confidence = ROOM_ONLY;
        }
        if (types.isEmpty() && c.impliedType != null) {
            types.add(c.impliedType);
            confidence = IMPLIED;
        }
        if (types.isEmpty()) {
            return fromContext(c, state);
        }

        Set<Device> found = new LinkedHashSet<>();
        boolean group = false;
        boolean guessed = false;
        String label = "devices";
        for (DeviceType type : types) {
            if (type != DeviceType.LIGHT) {
                found.addAll(devices.findByType(type));
            } else if (!c.rooms.isEmpty()) {
                c.rooms.forEach(room -> found.addAll(devices.findByTypeAndRoom(DeviceType.LIGHT, room)));
            } else if (c.all || c.pluralLight) {
                found.addAll(devices.findByType(DeviceType.LIGHT));
                group = true;
                label = "all lights";
                confidence = Math.min(confidence, GROUP);
            } else {
                // "the light" / "dim it": a light from earlier in this sentence, else the light used
                // most recently, else the first one - and in the last two cases offer the others
                Optional<Device> mentioned = state.lastMentioned.stream()
                        .filter(d -> d.getType() == DeviceType.LIGHT)
                        .findFirst();
                if (mentioned.isPresent()) {
                    found.add(mentioned.get());
                    confidence = Math.min(confidence, FROM_CONTEXT);
                    continue;
                }
                Optional<Device> recent = history
                        .mostRecentDevice(name -> devices.findByName(name).map(d -> d.getType() == DeviceType.LIGHT).orElse(false))
                        .flatMap(devices::findByName);
                found.add(recent.orElseGet(() -> devices.findByType(DeviceType.LIGHT).get(0)));
                confidence = Math.min(confidence, recent.isPresent() ? RECENT_LIGHT : DEFAULT_LIGHT);
                guessed = true;
            }
        }
        if (found.isEmpty()) {
            throw new InterpretationException("I couldn't find that device in your home.");
        }
        return new Resolution(List.copyOf(found), confidence, group, guessed, label);
    }

    /** No device named or implied: use the previous clause, then the shared history. */
    private Resolution fromContext(Clause c, ParseState state) {
        if (c.action == null) {
            throw new InterpretationException(NOT_UNDERSTOOD);
        }
        List<Device> recent = !state.lastMentioned.isEmpty()
                ? state.lastMentioned
                : history.lastDeviceNames().stream()
                        .map(devices::findByName)
                        .flatMap(Optional::stream)
                        .toList();
        if (recent.isEmpty()) {
            throw new InterpretationException("Which device should I " + c.action.verb() + "? For example: '"
                    + c.action.toPhrase("kitchen light", c.value) + "'.");
        }
        return new Resolution(recent, FROM_CONTEXT, recent.size() > 1, false, "previous devices");
    }

    /** On a light, "turn up" means brighten and "turn down" means dim. */
    private static Action adaptToDevice(Action action, DeviceType type) {
        if (type == DeviceType.LIGHT) {
            if (action == Action.INCREASE) {
                return Action.BRIGHTEN;
            }
            if (action == Action.DECREASE) {
                return Action.DIM;
            }
        }
        return action;
    }

    private static String names(List<Device> list) {
        return list.stream().map(Device::getName).collect(Collectors.joining(" and "));
    }

    /** What the parser learned about one clause. */
    private static final class Clause {
        final List<String> tokens;
        Action action;
        boolean actionInherited;
        boolean actionFromNumber;
        Integer value;
        final Set<DeviceType> types = EnumSet.noneOf(DeviceType.class);
        DeviceType impliedType;
        final Set<String> rooms = new LinkedHashSet<>();
        boolean pluralLight;
        boolean all;
        boolean everything;

        Clause(List<String> tokens) {
            this.tokens = tokens;
        }

        /** Drops clauses that are only filler, e.g. the "please" in "turn on the fan, please". */
        boolean isMeaningful() {
            return tokens.stream().anyMatch(t -> !Lexicon.FILLER.contains(t));
        }
    }

    /** Which devices a clause refers to, and how sure we are. */
    private record Resolution(List<Device> devices, double confidence, boolean group,
                              boolean guessedLight, String label) {
    }

    /** State carried from one clause to the next within one sentence. */
    private static final class ParseState {
        final List<String> alternatives = new ArrayList<>();
        List<Device> lastMentioned = List.of();
    }
}
