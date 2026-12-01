package com.javashell.command.builtin;

import com.javashell.command.BuiltinCommand;
import com.javashell.command.CommandResult;
import com.javashell.context.HistoryManager;
import com.javashell.context.ShellContext;

import java.util.List;
import java.util.StringJoiner;

/** {@code history [n]}: prints numbered history, optionally only the last {@code n} entries. */
public final class HistoryCommand implements BuiltinCommand {

    @Override
    public String name() {
        return "history";
    }

    @Override
    public String usage() {
        return "history [n]";
    }

    @Override
    public String description() {
        return "Show command history (only the last n entries if given)";
    }

    @Override
    public CommandResult execute(List<String> arguments, ShellContext context) {
        if (arguments.size() > 1) {
            return CommandResult.error("history: too many arguments");
        }

        HistoryManager history = context.getHistoryManager();
        List<String> entries;
        if (arguments.isEmpty()) {
            entries = history.getAll();
        } else {
            String raw = arguments.get(0);
            int limit;
            try {
                limit = Integer.parseInt(raw);
            } catch (NumberFormatException e) {
                return CommandResult.error("history: " + raw + ": numeric argument required");
            }
            if (limit < 0) {
                return CommandResult.error("history: " + raw + ": invalid number");
            }
            entries = history.getLast(limit);
        }

        if (entries.isEmpty()) {
            return CommandResult.ok();
        }
        int firstNumber = history.size() - entries.size() + 1; // numbers stay absolute, e.g. "history 2" -> 7, 8
        StringJoiner lines = new StringJoiner("\n");
        for (int i = 0; i < entries.size(); i++) {
            lines.add(String.format("%5d  %s", firstNumber + i, entries.get(i)));
        }
        return CommandResult.ok(lines.toString());
    }
}
