package com.javashell.context;

import java.util.ArrayList;
import java.util.List;

/** Keeps the list of commands entered during this session, oldest first. */
public final class HistoryManager {

    private final List<String> entries = new ArrayList<>();

    public void add(String command) {
        entries.add(command);
    }

    public int size() {
        return entries.size();
    }

    /** @return an immutable copy of every entry */
    public List<String> getAll() {
        return List.copyOf(entries);
    }

    /** @return an immutable copy of the most recent {@code limit} entries (fewer if history is shorter) */
    public List<String> getLast(int limit) {
        if (limit <= 0) {
            return List.of();
        }
        int from = Math.max(0, entries.size() - limit);
        return List.copyOf(entries.subList(from, entries.size()));
    }
}
