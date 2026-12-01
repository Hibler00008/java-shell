package com.javashell;

import com.javashell.command.CommandRegistry;
import com.javashell.command.builtin.CdCommand;
import com.javashell.command.builtin.EchoCommand;
import com.javashell.command.builtin.ExitCommand;
import com.javashell.command.builtin.ExportCommand;
import com.javashell.command.builtin.HelpCommand;
import com.javashell.command.builtin.HistoryCommand;
import com.javashell.command.builtin.PwdCommand;
import com.javashell.command.builtin.TypeCommand;
import com.javashell.context.HistoryManager;
import com.javashell.context.ShellContext;
import com.javashell.executor.CommandExecutor;
import com.javashell.executor.ExternalCommandRunner;
import com.javashell.executor.PathResolver;
import com.javashell.parser.CommandParser;

import java.io.BufferedReader;
import java.io.PrintStream;

/**
 * Composition root: the single place where objects are created and wired together.
 * Registering a new built-in command means adding one line here.
 */
public final class ShellFactory {

    private ShellFactory() {
    }

    /** Creates a shell with a fresh {@link ShellContext} that starts in the JVM's working directory. */
    public static Shell create(String prompt, BufferedReader in, PrintStream out, PrintStream err) {
        return create(prompt, new ShellContext(new HistoryManager()), in, out, err);
    }

    /** Creates a shell around an existing context (used by tests to control the start directory). */
    public static Shell create(String prompt, ShellContext context,
                               BufferedReader in, PrintStream out, PrintStream err) {
        CommandRegistry registry = new CommandRegistry();
        PathResolver pathResolver = new PathResolver();

        registry.register(new CdCommand());
        registry.register(new PwdCommand());
        registry.register(new EchoCommand());
        registry.register(new ExitCommand());
        registry.register(new HistoryCommand());
        registry.register(new ExportCommand());
        registry.register(new TypeCommand(registry, pathResolver));
        registry.register(new HelpCommand(registry));

        CommandExecutor executor = new CommandExecutor(registry, pathResolver, new ExternalCommandRunner());
        return new Shell(prompt, context, new CommandParser(), executor, in, out, err);
    }
}
