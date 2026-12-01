package com.javashell.executor;

import com.javashell.command.CommandResult;
import com.javashell.context.ShellContext;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Runs an executable file as a child process of the JVM.
 *
 * <p>The child inherits the terminal's stdin/stdout/stderr, so its output streams
 * live and interactive programs (cat, less, python) work. Only the exit code
 * comes back to the shell.
 */
public final class ExternalCommandRunner {

    private static final int EXIT_CANNOT_EXECUTE = 126;
    private static final int EXIT_INTERRUPTED = 130;

    public CommandResult run(Path executable, List<String> arguments, ShellContext context) {
        List<String> commandLine = new ArrayList<>(arguments.size() + 1);
        commandLine.add(executable.toString());
        commandLine.addAll(arguments);

        ProcessBuilder builder = new ProcessBuilder(commandLine)
                .directory(context.getCurrentDirectory().toFile()) // the shell's cwd, not the JVM's
                .inheritIO();

        Map<String, String> childEnvironment = builder.environment();
        childEnvironment.clear();
        childEnvironment.putAll(context.getEnvironment()); // includes anything set with `export`

        try {
            Process process = builder.start();
            return CommandResult.exited(process.waitFor());
        } catch (IOException e) {
            return CommandResult.error(executable.getFileName() + ": cannot execute: " + e.getMessage(),
                    EXIT_CANNOT_EXECUTE);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return CommandResult.error("shell: interrupted", EXIT_INTERRUPTED);
        }
    }
}
