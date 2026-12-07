package com.automation.voice.interpreter.parser;

import com.automation.voice.model.Action;
import com.automation.voice.model.DeviceType;

import java.util.Arrays;
import java.util.Collection;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * The vocabulary (terminal symbols) of the command language, plus helpers to normalize and
 * tokenize text.
 *
 * <p>Matching is always done on whole tokens, never substrings, so "fantastic" is not a fan,
 * "setup" does not contain "up" and "closet" does not mean "close".
 */
final class Lexicon {

    static final Set<String> LIGHT_WORDS = Set.of("light", "lights", "lamp", "lamps", "bulb", "bulbs");
    static final Set<String> PLURAL_LIGHT_WORDS = Set.of("lights", "lamps", "bulbs");
    static final Set<String> THERMOSTAT_WORDS = Set.of(
            "thermostat", "temperature", "temp", "heat", "heater", "heating", "ac", "aircon", "cooling", "climate");
    static final Set<String> FAN_WORDS = Set.of("fan", "fans");
    static final Set<String> DOOR_WORDS = Set.of("door", "doorlock", "deadbolt");

    /** Extra words people use for each room, beyond the room's own name. */
    static final Map<String, Set<String>> ROOM_ALIASES = Map.of(
            "living room", Set.of("living", "livingroom", "lounge", "hall"),
            "bedroom", Set.of("bedroom", "bedrooms", "bed", "master"),
            "kitchen", Set.of("kitchen", "kitchens"));

    static final Set<String> ON_WORDS = Set.of("on", "enable", "activate", "start", "open");
    static final Set<String> OFF_WORDS = Set.of("off", "disable", "deactivate", "stop", "kill", "close");
    static final Set<String> DIM_WORDS = Set.of("dim", "dimmer", "darker");
    static final Set<String> BRIGHTEN_WORDS = Set.of("brighten", "brighter");
    static final Set<String> INCREASE_WORDS = Set.of(
            "increase", "raise", "higher", "up", "boost", "warmer", "hotter", "faster", "more");
    static final Set<String> DECREASE_WORDS = Set.of(
            "decrease", "lower", "reduce", "down", "cooler", "colder", "slower", "less");
    static final Set<String> SET_WORDS = Set.of("set", "change", "adjust", "make", "put", "configure");

    static final Set<String> ALL_WORDS = Set.of("all", "every", "everything");
    static final Set<String> FILLER = Set.of(
            "please", "thanks", "thank", "you", "now", "ok", "okay", "the", "a", "an", "my",
            "kindly", "hey", "just", "and", "then", "also");

    /** Clauses are separated by punctuation or by joining words: "X and Y", "X then Y". */
    private static final String CLAUSE_SEPARATOR = "\\s*[,;]\\s*|\\s+(?:and then|then|and|also)\\s+";

    private Lexicon() {
    }

    /**
     * Lower-cases text and reduces it to words, numbers and clause punctuation.
     * "Set the Temp to 72°F!" becomes "set the temp to 72 degrees f".
     */
    static String normalize(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw.toLowerCase(Locale.ROOT)
                .replace("°", " degrees ")
                .replace("%", " percent ")
                .replaceAll("[’'`]", "");
        s = s.replaceAll("\\b(\\d{1,3})\\s*f\\b", "$1 degrees");
        s = s.replaceAll("[^a-z0-9,;\\s]", " ");
        return s.replaceAll("\\s+", " ").trim();
    }

    static List<String> splitClauses(String text) {
        return Arrays.stream(text.split(CLAUSE_SEPARATOR))
                .map(String::trim)
                .filter(part -> !part.isEmpty())
                .toList();
    }

    static List<String> tokens(String clause) {
        String trimmed = clause.replaceAll("[,;]", " ").trim();
        return trimmed.isEmpty() ? List.of() : List.of(trimmed.split("\\s+"));
    }

    static boolean containsAny(Collection<String> tokens, Set<String> words) {
        for (String token : tokens) {
            if (words.contains(token)) {
                return true;
            }
        }
        return false;
    }

    /** True if the words appear next to each other, in order. */
    static boolean containsPhrase(List<String> tokens, String... words) {
        outer:
        for (int i = 0; i + words.length <= tokens.size(); i++) {
            for (int j = 0; j < words.length; j++) {
                if (!tokens.get(i + j).equals(words[j])) {
                    continue outer;
                }
            }
            return true;
        }
        return false;
    }

    /**
     * Picks the action from a clause. Earlier rules win, which settles cases like "turn down"
     * (DECREASE, not OFF) and "open the door" (UNLOCK, not ON).
     */
    static Action detectAction(List<String> tokens) {
        boolean door = containsAny(tokens, DOOR_WORDS);

        if (tokens.contains("unlock") || containsPhrase(tokens, "un", "lock") || (door && tokens.contains("open"))) {
            return Action.UNLOCK;
        }
        if (isLockVerb(tokens) || tokens.contains("secure") || (door && tokens.contains("close"))) {
            return Action.LOCK;
        }
        if (containsAny(tokens, OFF_WORDS) || containsPhrase(tokens, "shut", "down")
                || containsPhrase(tokens, "power", "down")) {
            return Action.OFF;
        }
        if (containsAny(tokens, ON_WORDS)) {
            return Action.ON;
        }
        if (containsAny(tokens, DIM_WORDS)) {
            return Action.DIM;
        }
        if (containsAny(tokens, BRIGHTEN_WORDS)) {
            return Action.BRIGHTEN;
        }
        if (containsAny(tokens, INCREASE_WORDS)) {
            return Action.INCREASE;
        }
        if (containsAny(tokens, DECREASE_WORDS)) {
            return Action.DECREASE;
        }
        if (containsAny(tokens, SET_WORDS)) {
            return Action.SET;
        }
        return null;
    }

    /** "lock the door" uses lock as a verb; "the door lock" uses it as a noun. */
    private static boolean isLockVerb(List<String> tokens) {
        for (int i = 0; i < tokens.size(); i++) {
            if (tokens.get(i).equals("lock") && (i == 0 || !tokens.get(i - 1).equals("door"))) {
                return true;
            }
        }
        return false;
    }

    /** The first 1-3 digit number in the clause, or {@code null}. */
    static Integer findNumber(List<String> tokens) {
        for (String token : tokens) {
            if (token.matches("\\d{1,3}")) {
                return Integer.valueOf(token);
            }
        }
        return null;
    }

    /** Device types named directly: "fan", "thermostat", "lights", "door". */
    static Set<DeviceType> mentionedDeviceTypes(List<String> tokens) {
        Set<DeviceType> types = EnumSet.noneOf(DeviceType.class);
        if (containsAny(tokens, LIGHT_WORDS)) {
            types.add(DeviceType.LIGHT);
        }
        if (containsAny(tokens, THERMOSTAT_WORDS)) {
            types.add(DeviceType.THERMOSTAT);
        }
        if (containsAny(tokens, FAN_WORDS)) {
            types.add(DeviceType.FAN);
        }
        if (containsAny(tokens, DOOR_WORDS)) {
            types.add(DeviceType.DOOR_LOCK);
        }
        return types;
    }

    /** A device type implied by the wording when none is named: "warmer" means the thermostat. */
    static DeviceType impliedDeviceType(List<String> tokens) {
        if (containsAny(tokens, Set.of("lock", "unlock", "secure", "deadbolt"))) {
            return DeviceType.DOOR_LOCK;
        }
        if (containsAny(tokens, Set.of("warmer", "hotter", "cooler", "colder", "degrees"))) {
            return DeviceType.THERMOSTAT;
        }
        if (containsAny(tokens, Set.of("dim", "dimmer", "darker", "brighten", "brighter", "brightness"))) {
            return DeviceType.LIGHT;
        }
        if (containsAny(tokens, Set.of("speed", "faster", "slower"))) {
            return DeviceType.FAN;
        }
        return null;
    }

    /** Which of the house's rooms the clause mentions. */
    static Set<String> mentionedRooms(List<String> tokens, Set<String> knownRooms) {
        Set<String> found = new LinkedHashSet<>();
        for (String room : knownRooms) {
            Set<String> aliases = ROOM_ALIASES.getOrDefault(room, Set.of());
            if (containsAny(tokens, aliases) || containsPhrase(tokens, room.split(" "))) {
                found.add(room);
            }
        }
        return found;
    }
}
