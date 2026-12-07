package com.automation.voice.service;

import com.automation.voice.model.CommandResult;

import java.util.List;

/** Results of executing a batch of commands. {@code success} is true only if every command succeeded. */
public record ExecutionReport(boolean success, String summary, List<CommandResult> results) {
}
