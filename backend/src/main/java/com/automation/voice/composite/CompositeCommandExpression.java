package com.automation.voice.composite;

import com.automation.voice.interpreter.CommandExpression;
import com.automation.voice.interpreter.InterpretationContext;
import com.automation.voice.interpreter.InterpretationException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <b>Composite</b> of the Composite pattern, and <b>NonterminalExpression</b> of the
 * Interpreter pattern.
 *
 * <p>Holds child expressions (leaves or other composites) and interprets them in order.
 * "Turn on the kitchen light and the fan", "turn off all lights" and scenes such as
 * "good night" are all built from this class. The rest of the system sees one
 * {@link CommandExpression} and does not care how many devices are behind it.
 */
public class CompositeCommandExpression implements CommandExpression {

    private final String name;
    private final List<CommandExpression> children = new ArrayList<>();

    public CompositeCommandExpression(String name) {
        this.name = name == null || name.isBlank() ? "composite" : name.trim();
    }

    public CompositeCommandExpression(String name, List<? extends CommandExpression> children) {
        this(name);
        children.forEach(this::add);
    }

    public CompositeCommandExpression add(CommandExpression child) {
        children.add(Objects.requireNonNull(child, "child"));
        return this;
    }

    public List<CommandExpression> getChildren() {
        return Collections.unmodifiableList(children);
    }

    public String getName() {
        return name;
    }

    @Override
    public void interpret(InterpretationContext context) {
        if (children.isEmpty()) {
            throw new InterpretationException("'" + name + "' has nothing to do.");
        }
        for (CommandExpression child : children) {
            child.interpret(context);
        }
    }

    /** A chain is only as certain as its least certain link. */
    @Override
    public double getConfidence() {
        return children.stream().mapToDouble(CommandExpression::getConfidence).min().orElse(0.0);
    }

    @Override
    public String describe() {
        return name + children.stream()
                .map(CommandExpression::describe)
                .collect(Collectors.joining(", ", "[", "]"));
    }
}
