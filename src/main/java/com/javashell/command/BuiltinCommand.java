package com.javashell.command;

import com.javashell.context.ShellContext;

import java.util.List;

/** Command Pattern interface: every built-in command is one class implementing this. */
public interface BuiltinCommand {

    /** The word the user types, e.g. {@code cd}. */
    String name();

    /** Syntax shown by {@code help}, e.g. {@code cd [dir]}. */
    String usage();

    /** One-line summary shown by {@code help}. */
    String description();

    /**
     * Runs the command.
     *
     * @param arguments the tokens after the command name
     * @param context   shared shell state (may be read and modified)
     */
    CommandResult execute(List<String> arguments, ShellContext context);
}
