package com.automation.voice.dto;

import com.automation.voice.service.ExecutionReport;
import com.automation.voice.service.InterpretationResult;

/**
 * Response of the command endpoints. {@code interpretation} and/or {@code execution} are present
 * depending on the endpoint; null fields are left out of the JSON.
 */
public record CommandResponse(boolean success, InterpretationResult interpretation, ExecutionReport execution) {
}
