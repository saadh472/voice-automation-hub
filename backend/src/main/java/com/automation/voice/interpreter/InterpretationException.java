package com.automation.voice.interpreter;

/** Thrown when a sentence cannot be turned into valid commands. The message is shown to the user. */
public class InterpretationException extends RuntimeException {

    public InterpretationException(String message) {
        super(message);
    }
}
