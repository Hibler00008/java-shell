package com.javashell.command.builtin;

import com.javashell.command.BuiltinCommand;
import com.javashell.command.CommandResult;
import com.javashell.context.ShellContext;

import java.util.List;
import java.util.StringJoiner;
import java.util.regex.Pattern;

/** {@code export NAME=VALUE ...}: sets variables that every child process will inherit. */
public final class ExportCommand implements BuiltinCommand {

    private static final Pattern VALID_NAME = Pattern.compile("[A-Za-z_][A-Za-z0-9_]*");

    @Override
    public String name() {
        return "export";
    }

    @Override
    public String usage() {
        return "export NAME=VALUE...";
    }

    @Override
    public String description() {
        return "Set environment variables for child processes";
    }

    @Override
    public CommandResult execute(List<String> arguments, ShellContext context) {
        if (arguments.isEmpty()) {
            return CommandResult.error("export: usage: export NAME=VALUE ...");
        }

        StringJoiner errors = new StringJoiner("\n");
        for (String argument : arguments) {
            int equals = argument.indexOf('=');
            if (equals <= 0) {
                errors.add("export: " + argument + ": expected NAME=VALUE");
                continue;
            }
            String name = argument.substring(0, equals);
            if (!VALID_NAME.matcher(name).matches()) {
                errors.add("export: `" + name + "': not a valid identifier");
                continue;
            }
            context.setEnvironmentVariable(name, argument.substring(equals + 1));
        }
        return errors.length() == 0 ? CommandResult.ok() : CommandResult.error(errors.toString());
    }
}
