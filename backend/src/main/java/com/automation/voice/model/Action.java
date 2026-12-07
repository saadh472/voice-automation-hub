package com.automation.voice.model;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Locale;

/** The verbs of the command language. */
public enum Action {
    ON, OFF, INCREASE, DECREASE, SET, DIM, BRIGHTEN, LOCK, UNLOCK;

    /** Lets API clients send "on", "On" or "ON". */
    @JsonCreator
    public static Action fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Action is required");
        }
        try {
            return Action.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown action: " + value);
        }
    }

    /** Verb used in user-facing messages, e.g. "turn off", "dim". */
    public String verb() {
        return switch (this) {
            case ON -> "turn on";
            case OFF -> "turn off";
            case INCREASE -> "turn up";
            case DECREASE -> "turn down";
            default -> name().toLowerCase(Locale.ROOT);
        };
    }

    /** Renders this action back into an example sentence, e.g. "Turn on the kitchen light". */
    public String toPhrase(String device, Integer value) {
        String target = value == null ? "" : " to " + value;
        return switch (this) {
            case ON -> "Turn on the " + device;
            case OFF -> "Turn off the " + device;
            case INCREASE -> "Turn up the " + device + target;
            case DECREASE -> "Turn down the " + device + target;
            case SET -> "Set the " + device + target;
            case DIM -> "Dim the " + device + target;
            case BRIGHTEN -> "Brighten the " + device + target;
            case LOCK -> "Lock the " + device;
            case UNLOCK -> "Unlock the " + device;
        };
    }
}
