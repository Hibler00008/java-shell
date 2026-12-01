package com.javashell.command.builtin;

import com.javashell.command.BuiltinCommand;
import com.javashell.command.CommandResult;
import com.javashell.context.ShellContext;

import java.util.List;

/** {@code pwd}: prints the directory stored in the {@link ShellContext}. */
public final class PwdCommand implements BuiltinCommand {

    @Override
    public String name() {
        return "pwd";
    }

    @Override
    public String usage() {
        return "pwd";
    }

    @Override
    public String description() {
        return "Print the current directory";
    }

    @Override
    public CommandResult execute(List<String> arguments, ShellContext context) {
        return CommandResult.ok(context.getCurrentDirectory().toString());
    }
}
