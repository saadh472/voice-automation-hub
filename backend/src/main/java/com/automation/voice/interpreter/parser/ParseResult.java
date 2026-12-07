package com.automation.voice.interpreter.parser;

import com.automation.voice.interpreter.CommandExpression;

import java.util.List;

/**
 * Output of the parser.
 *
 * @param expression   root of the abstract syntax tree
 * @param alternatives other readings worth offering when the sentence was ambiguous,
 *                     e.g. which light "the light" might have meant
 */
public record ParseResult(CommandExpression expression, List<String> alternatives) {

    public ParseResult {
        alternatives = List.copyOf(alternatives);
    }
}
