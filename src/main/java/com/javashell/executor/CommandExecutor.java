package com.javashell.executor;

import com.javashell.command.BuiltinCommand;
import com.javashell.command.CommandRegistry;
import com.javashell.command.CommandResult;
import com.javashell.context.ShellContext;
import com.javashell.parser.ParsedCommand;

import java.nio.file.Path;
import java.util.Optional;

/**
 * Decides how a parsed command is run: built-in first, then an executable found
 * via PATH, otherwise "command not found" (exit code 127, as in bash).
 */
public final class CommandExecutor {

    private static final int EXIT_NOT_FOUND = 127;

    private final CommandRegistry registry;
    private final PathResolver pathResolver;
    private final ExternalCommandRunner externalRunner;

    public CommandExecutor(CommandRegistry registry, PathResolver pathResolver,
                           ExternalCommandRunner externalRunner) {
        this.registry = registry;
        this.pathResolver = pathResolver;
        this.externalRunner = externalRunner;
    }

    public CommandResult execute(ParsedCommand command, ShellContext context) {
        Optional<BuiltinCommand> builtin = registry.find(command.name());
        if (builtin.isPresent()) {
            return builtin.get().execute(command.arguments(), context);
        }

        Optional<Path> executable = pathResolver.resolve(command.name(), context);
        if (executable.isPresent()) {
            return externalRunner.run(executable.get(), command.arguments(), context);
        }

        return CommandResult.error(command.name() + ": command not found", EXIT_NOT_FOUND);
    }
}
