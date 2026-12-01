package com.javashell.command.builtin;

import com.javashell.command.BuiltinCommand;
import com.javashell.command.CommandResult;
import com.javashell.context.ShellContext;

import java.util.List;

/** {@code exit [code]}: asks the REPL to stop. Without a code, uses the last command's exit code. */
public final class ExitCommand implements BuiltinCommand {

    @Override
    public String name() {
        return "exit";
    }

    @Override
    public String usage() {
        return "exit [code]";
    }

    @Override
    public String description() {
        return "Leave the shell";
    }

    @Override
    public CommandResult execute(List<String> arguments, ShellContext context) {
        if (arguments.size() > 1) {
            return CommandResult.error("exit: too many arguments");
        }
        int code = context.getLastExitCode();
        if (!arguments.isEmpty()) {
            try {
                code = Integer.parseInt(arguments.get(0));
            } catch (NumberFormatException e) {
                return CommandResult.error("exit: " + arguments.get(0) + ": numeric argument required", 2);
            }
        }
        context.requestExit(code & 0xFF); // Linux keeps only the low 8 bits of an exit status
        return CommandResult.ok();
    }
}
