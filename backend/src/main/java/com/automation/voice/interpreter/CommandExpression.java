package com.automation.voice.interpreter;

/**
 * <b>AbstractExpression</b> of the Interpreter pattern, and <b>Component</b> of the
 * Composite pattern.
 *
 * <p>The {@link com.automation.voice.interpreter.parser.CommandParser} turns a sentence into a
 * tree of expressions (the abstract syntax tree). Interpreting the tree against an
 * {@link InterpretationContext} checks every node and produces the list of executable
 * {@link com.automation.voice.model.DeviceCommand}s.
 *
 * <pre>
 * "turn off the lights and lock the door"
 *
 *   CompositeCommandExpression(sequence)
 *   ├── CompositeCommandExpression(all lights)
 *   │   ├── DeviceCommandExpression(OFF, living room light)
 *   │   ├── DeviceCommandExpression(OFF, bedroom light)
 *   │   └── DeviceCommandExpression(OFF, kitchen light)
 *   └── DeviceCommandExpression(LOCK, door lock)
 * </pre>
 */
public interface CommandExpression {

    /**
     * Interprets this node, adding resulting commands to the context.
     *
     * @throws InterpretationException with a user-facing explanation if the command is invalid
     */
    void interpret(InterpretationContext context);

    /** How sure the parser is that it understood this part of the sentence, from 0 to 1. */
    double getConfidence();

    /** Readable form of this subtree, e.g. {@code sequence[ON(fan), LOCK(door lock)]}. */
    String describe();
}
