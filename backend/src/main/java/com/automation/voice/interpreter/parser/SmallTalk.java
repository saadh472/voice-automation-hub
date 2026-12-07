package com.automation.voice.interpreter.parser;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Friendly replies for input that is conversation rather than a command. */
final class SmallTalk {

    static final String HELP = "I can switch lights on and off, dim them, set the thermostat, change the fan speed, "
            + "lock the door and run scenes like 'good night' or 'movie mode'. "
            + "Try 'set the thermostat to 72' or 'turn off all the lights'.";

    private static final Set<String> GREETINGS = Set.of("hi", "hello", "hey", "howdy", "yo", "sup", "greetings", "hiya");
    private static final Set<String> QUESTION_STARTERS = Set.of(
            "what", "whats", "how", "why", "when", "where", "who", "which", "is", "are", "does", "do");

    private SmallTalk() {
    }

    /**
     * True for questions asking for information ("is the light on?", "what can you do?"). These
     * must not run as commands, even though "is the kitchen light on" contains "on". Polite
     * requests like "can you turn on the fan" are commands and return false.
     */
    static boolean isInformationQuestion(List<String> tokens) {
        return !tokens.isEmpty() && QUESTION_STARTERS.contains(tokens.get(0));
    }

    /** A reply when the text is a greeting, a thank-you or a question. */
    static Optional<String> replyTo(String rawText, List<String> tokens) {
        if (tokens.isEmpty()) {
            return Optional.empty();
        }
        String first = tokens.get(0);
        if (GREETINGS.contains(first) || Lexicon.containsPhrase(tokens, "good", "afternoon")
                || Lexicon.containsPhrase(tokens, "good", "evening")) {
            return Optional.of("Hello! I'm your Voice Automation Hub. " + HELP);
        }
        if (tokens.contains("thanks") || tokens.contains("thank")) {
            return Optional.of("You're welcome!");
        }
        if (isInformationQuestion(tokens) || (rawText != null && rawText.trim().endsWith("?"))) {
            return Optional.of(HELP);
        }
        return Optional.empty();
    }
}
