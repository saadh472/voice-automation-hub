package com.automation.voice.model;

import java.util.List;

/** One executed utterance as stored in the shared command history. */
public record HistoryEntry(long id, String timestamp, String rawCommand, double confidence,
                           boolean success, List<CommandResult> results) {

    public HistoryEntry {
        results = List.copyOf(results);
    }
}
