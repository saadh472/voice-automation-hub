package com.automation.voice.repository;

import com.automation.voice.model.CommandResult;
import com.automation.voice.model.HistoryEntry;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Predicate;

/**
 * Part of the <b>Shared Repository</b>: the command history.
 *
 * <p>The history is also the conversation context. The parser reads it to resolve "turn it off"
 * (the devices used last) and "dim the light" (the light used most recently). Interpreters
 * share context through this store, not by calling each other.
 *
 * <p>Bounded to {@value #MAX_ENTRIES} entries, newest first. All access is synchronized.
 */
@Repository
public class CommandHistoryRepository {

    public static final int MAX_ENTRIES = 200;

    private final Deque<HistoryEntry> entries = new ArrayDeque<>();
    private final AtomicLong ids = new AtomicLong();

    public synchronized HistoryEntry save(String rawCommand, double confidence, List<CommandResult> results) {
        boolean success = !results.isEmpty() && results.stream().allMatch(CommandResult::success);
        HistoryEntry entry = new HistoryEntry(ids.incrementAndGet(), LocalDateTime.now().toString(),
                rawCommand, confidence, success, results);
        entries.addFirst(entry);
        while (entries.size() > MAX_ENTRIES) {
            entries.removeLast();
        }
        return entry;
    }

    /** All entries, newest first. */
    public synchronized List<HistoryEntry> findAll() {
        return new ArrayList<>(entries);
    }

    /** Devices successfully controlled by the most recent utterance that did anything. */
    public synchronized List<String> lastDeviceNames() {
        for (HistoryEntry entry : entries) {
            List<String> names = entry.results().stream()
                    .filter(CommandResult::success)
                    .map(CommandResult::device)
                    .distinct()
                    .toList();
            if (!names.isEmpty()) {
                return names;
            }
        }
        return List.of();
    }

    /** The most recently controlled device whose name matches {@code filter}. */
    public synchronized Optional<String> mostRecentDevice(Predicate<String> filter) {
        for (HistoryEntry entry : entries) {
            for (CommandResult result : entry.results()) {
                if (result.success() && filter.test(result.device())) {
                    return Optional.of(result.device());
                }
            }
        }
        return Optional.empty();
    }

    public synchronized int size() {
        return entries.size();
    }

    public synchronized void clear() {
        entries.clear();
    }
}
