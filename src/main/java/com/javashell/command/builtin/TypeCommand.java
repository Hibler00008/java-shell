package com.javashell.command.builtin;

import com.javashell.command.BuiltinCommand;
import com.javashell.command.CommandRegistry;
import com.javashell.command.CommandResult;
import com.javashell.context.ShellContext;
import com.javashell.executor.PathResolver;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.StringJoiner;

/** {@code type name...}: tells whether each name is a built-in, an executable on PATH, or unknown. */
public final class TypeCommand implements BuiltinCommand {

    private final CommandRegistry registry;
    private final PathResolver pathResolver;

    public TypeCommand(CommandRegistry registry, PathResolver pathResolver) {
        this.registry = registry;
        this.pathResolver = pathResolver;
    }

    @Override
    public String name() {
        return "type";
    }

    @Override
    public String usage() {
        return "type name...";
    }

    @Override
    public String description() {
        return "Show how a command name would be interpreted";
    }

    @Override
    public CommandResult execute(List<String> arguments, ShellContext context) {
        StringJoiner found = new StringJoiner("\n");
        StringJoiner missing = new StringJoiner("\n");

        for (String name : arguments) {
            if (registry.find(name).isPresent()) {
                found.add(name + " is a shell builtin");
                continue;
            }
            Optional<Path> executable = pathResolver.resolve(name, context);
            if (executable.isPresent()) {
                found.add(name + " is " + executable.get());
            } else {
                missing.add("type: " + name + ": not found");
            }
        }

        String output = found.length() == 0 ? null : found.toString();
        String error = missing.length() == 0 ? null : missing.toString();
        return new CommandResult(output, error, error == null ? 0 : 1);
    }
}
