package com.automation.voice.visitor;

/** What a device reports back after a command is applied to it. */
public record ExecutionResult(boolean success, String message) {

    public static ExecutionResult ok(String format, Object... args) {
        return new ExecutionResult(true, String.format(format, args));
    }

    public static ExecutionResult failure(String message) {
        return new ExecutionResult(false, message);
    }
}
