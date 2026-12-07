package com.automation.voice.dto;

import java.time.LocalDateTime;

/** Uniform error body: {@code {"success": false, "error": "...", "timestamp": "..."}}. */
public record ErrorResponse(boolean success, String error, String timestamp) {

    public static ErrorResponse of(String message) {
        return new ErrorResponse(false, message, LocalDateTime.now().toString());
    }
}
