package com.automation.voice.dto;

/** Body of {@code POST /api/commands} and {@code POST /api/interpret}: {@code {"command": "turn on the fan"}}. */
public record CommandRequest(String command) {
}
