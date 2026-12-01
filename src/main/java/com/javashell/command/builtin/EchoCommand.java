package com.javashell.command.builtin;

import com.javashell.command.BuiltinCommand;
import com.javashell.command.CommandResult;
import com.javashell.context.ShellContext;

import java.util.List;

/** {@code echo [text...]}: prints its arguments separated by single spaces. */
public final class EchoCommand implements BuiltinCommand {

    @Override
    public String name() {
        return "echo";
    }

    @Override
    public String usage() {
        return "echo [text...]";
    }

    @Override
    public String description() {
        return "Print the arguments";
    }

    @Override
    public CommandResult execute(List<String> arguments, ShellContext context) {
        return CommandResult.ok(String.join(" ", arguments)); // no arguments -> one blank line
    }
}
