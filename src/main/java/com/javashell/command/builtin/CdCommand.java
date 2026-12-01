package com.javashell.command.builtin;

import com.javashell.command.BuiltinCommand;
import com.javashell.command.CommandResult;
import com.javashell.context.ShellContext;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** {@code cd [dir]}: changes the directory stored in the {@link ShellContext}. */
public final class CdCommand implements BuiltinCommand {

    @Override
    public String name() {
        return "cd";
    }

    @Override
    public String usage() {
        return "cd [dir]";
    }

    @Override
    public String description() {
        return "Change the current directory (no argument: go to HOME)";
    }

    @Override
    public CommandResult execute(List<String> arguments, ShellContext context) {
        if (arguments.size() > 1) {
            return CommandResult.error("cd: too many arguments");
        }
        String requested = arguments.isEmpty() ? "~" : arguments.get(0);

        String expanded = expandHome(requested, context);
        if (expanded == null) {
            return CommandResult.error("cd: HOME not set");
        }

        Path target = context.resolvePath(expanded);
        if (!Files.exists(target)) {
            return CommandResult.error("cd: " + requested + ": No such file or directory");
        }
        if (!Files.isDirectory(target)) {
            return CommandResult.error("cd: " + requested + ": Not a directory");
        }
        if (!Files.isExecutable(target)) { // for a directory, "execute" means permission to enter it
            return CommandResult.error("cd: " + requested + ": Permission denied");
        }

        context.setCurrentDirectory(target);
        return CommandResult.ok();
    }

    /** Replaces a leading {@code ~} with HOME. Returns {@code null} if HOME is needed but unset. */
    private static String expandHome(String path, ShellContext context) {
        if (!path.equals("~") && !path.startsWith("~/")) {
            return path;
        }
        return context.getEnvironmentVariable("HOME")
                .map(home -> home + path.substring(1))
                .orElse(null);
    }
}
