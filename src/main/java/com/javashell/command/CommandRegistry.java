package com.javashell.command;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Maps command names to built-in commands. A TreeMap keeps {@code help} output alphabetical. */
public final class CommandRegistry {

    private final Map<String, BuiltinCommand> commands = new TreeMap<>();

    public void register(BuiltinCommand command) {
        if (commands.putIfAbsent(command.name(), command) != null) {
            throw new IllegalArgumentException("Duplicate built-in command: " + command.name());
        }
    }

    public Optional<BuiltinCommand> find(String name) {
        return Optional.ofNullable(commands.get(name));
    }

    public Collection<BuiltinCommand> all() {
        return Collections.unmodifiableCollection(commands.values());
    }
}
