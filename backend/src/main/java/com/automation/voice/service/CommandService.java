package com.automation.voice.service;

import com.automation.voice.composite.SceneExpression;
import com.automation.voice.interpreter.CommandExpression;
import com.automation.voice.interpreter.InterpretationContext;
import com.automation.voice.interpreter.InterpretationException;
import com.automation.voice.interpreter.parser.CommandParser;
import com.automation.voice.interpreter.parser.ParseResult;
import com.automation.voice.model.CommandResult;
import com.automation.voice.model.Device;
import com.automation.voice.model.DeviceCommand;
import com.automation.voice.repository.CommandHistoryRepository;
import com.automation.voice.repository.DeviceRepository;
import com.automation.voice.visitor.CommandExecutionVisitor;
import com.automation.voice.visitor.CommandValidationVisitor;
import com.automation.voice.visitor.ExecutionResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Runs the two stages of the pipeline:
 * <ol>
 *   <li><b>Interpret</b>: parse the text into an expression tree (Interpreter + Composite) and
 *       interpret the tree into {@link DeviceCommand}s.</li>
 *   <li><b>Execute</b>: apply each command to its device through visitors (Visitor), then record
 *       the outcome in the shared history (Shared Repository).</li>
 * </ol>
 * This is a stateless Spring singleton. All state lives in the repositories.
 */
@Service
public class CommandService {

    public static final int MAX_COMMAND_LENGTH = 500;

    private static final Logger log = LoggerFactory.getLogger(CommandService.class);

    private final CommandParser parser;
    private final DeviceRepository devices;
    private final CommandHistoryRepository history;

    public CommandService(CommandParser parser, DeviceRepository devices, CommandHistoryRepository history) {
        this.parser = parser;
        this.devices = devices;
        this.history = history;
    }

    /** Understands a sentence without changing any device. */
    public InterpretationResult interpret(String text) {
        String raw = requireText(text);
        ParseResult parsed = parser.parse(raw);
        CommandExpression tree = parsed.expression();

        InterpretationContext context = new InterpretationContext(devices);
        tree.interpret(context);

        String scene = tree instanceof SceneExpression s ? s.getSceneName() : null;
        double confidence = Math.round(tree.getConfidence() * 100) / 100.0;
        log.info("Interpreted '{}' as {} (confidence {})", raw, tree.describe(), confidence);
        return new InterpretationResult(raw, context.getCommands(), confidence, parsed.alternatives(),
                tree.describe(), scene);
    }

    /** Executes commands, e.g. ones from {@link #interpret} or sent directly by a client. */
    public ExecutionReport execute(List<DeviceCommand> commands, String rawCommand, double confidence) {
        if (commands == null || commands.isEmpty()) {
            throw new InterpretationException("There are no commands to execute.");
        }
        List<CommandResult> results = commands.stream().map(this::executeOne).toList();
        boolean success = results.stream().allMatch(CommandResult::success);
        String summary = results.stream().map(CommandResult::message).collect(Collectors.joining("; "));

        String label = rawCommand != null && !rawCommand.isBlank() ? rawCommand.trim() : describe(commands);
        history.save(label, confidence, results);
        return new ExecutionReport(success, summary, results);
    }

    /** Interprets and executes in one call, so the raw text and its commands stay together. */
    public CommandOutcome run(String text) {
        InterpretationResult interpretation = interpret(text);
        ExecutionReport execution = execute(interpretation.commands(), interpretation.rawCommand(),
                interpretation.confidence());
        return new CommandOutcome(interpretation, execution);
    }

    private CommandResult executeOne(DeviceCommand command) {
        Optional<Device> found = devices.findByName(command.device());
        if (found.isEmpty()) {
            return new CommandResult(command.device(), command.action(), command.parameter(), false,
                    "Unknown device: " + command.device(), Map.of());
        }
        Device device = found.get();
        synchronized (device) {
            Optional<String> problem = device.accept(new CommandValidationVisitor(command.action(), command.parameter()));
            ExecutionResult result = problem
                    .map(ExecutionResult::failure)
                    .orElseGet(() -> device.accept(new CommandExecutionVisitor(command.action(), command.parameter())));
            return new CommandResult(device.getName(), command.action(), command.parameter(),
                    result.success(), result.message(), devices.snapshot(device));
        }
    }

    private static String requireText(String text) {
        if (text == null || text.isBlank()) {
            throw new InterpretationException("Please say or type a command.");
        }
        String trimmed = text.trim();
        if (trimmed.length() > MAX_COMMAND_LENGTH) {
            throw new InterpretationException("That command is too long (max " + MAX_COMMAND_LENGTH + " characters).");
        }
        return trimmed;
    }

    private static String describe(List<DeviceCommand> commands) {
        return commands.stream()
                .map(c -> c.action().toPhrase(c.device(), c.parameter()))
                .collect(Collectors.joining(", "));
    }

    /** Interpretation and execution of one utterance. */
    public record CommandOutcome(InterpretationResult interpretation, ExecutionReport execution) {
    }
}
