package com.javashell.command;

/**
 * Outcome of running one command.
 *
 * <p>Built-ins never print anything themselves: they return a CommandResult and
 * the {@code Shell} decides how and when to print it. {@code output} and
 * {@code error} are {@code null} when there is nothing to show, so an empty
 * string can mean "print one blank line" (as {@code echo} with no arguments does).
 *
 * @param output   text for standard output, without a trailing newline, or {@code null}
 * @param error    text for standard error, without a trailing newline, or {@code null}
 * @param exitCode 0 for success, non-zero for failure (Linux convention)
 */
public record CommandResult(String output, String error, int exitCode) {

    public static CommandResult ok() {
        return new CommandResult(null, null, 0);
    }

    public static CommandResult ok(String output) {
        return new CommandResult(output, null, 0);
    }

    public static CommandResult error(String message) {
        return error(message, 1);
    }

    public static CommandResult error(String message, int exitCode) {
        return new CommandResult(null, message, exitCode);
    }

    /** Result of a process that already wrote its own output; only the exit code is known. */
    public static CommandResult exited(int exitCode) {
        return new CommandResult(null, null, exitCode);
    }

    public boolean hasOutput() {
        return output != null;
    }

    public boolean hasError() {
        return error != null;
    }
}
