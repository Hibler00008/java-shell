package com.javashell.command.builtin;

import com.javashell.command.BuiltinCommand;
import com.javashell.command.CommandRegistry;
import com.javashell.command.CommandResult;
import com.javashell.context.ShellContext;

import java.util.List;
import java.util.StringJoiner;

/** {@code help}: lists every registered built-in, so new commands appear automatically. */
public final class HelpCommand implements BuiltinCommand {

    private final CommandRegistry registry;

    public HelpCommand(CommandRegistry registry) {
        this.registry = registry;
    }

    @Override
    public String name() {
        return "help";
    }

    @Override
    public String usage() {
        return "help";
    }

    @Override
    public String description() {
        return "List the built-in commands";
    }

    @Override
    public CommandResult execute(List<String> arguments, ShellContext context) {
        StringJoiner text = new StringJoiner("\n");
        text.add("Built-in commands:");
        for (BuiltinCommand command : registry.all()) {
            text.add(String.format("  %-22s %s", command.usage(), command.description()));
        }
        text.add("Any other name is searched for in the directories listed in PATH.");
        return CommandResult.ok(text.toString());
    }
}
