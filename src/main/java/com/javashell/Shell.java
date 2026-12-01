package com.javashell;

import com.javashell.command.CommandResult;
import com.javashell.context.ShellContext;
import com.javashell.executor.CommandExecutor;
import com.javashell.parser.CommandParseException;
import com.javashell.parser.CommandParser;
import com.javashell.parser.ParsedCommand;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;

/**
 * The REPL (Read-Eval-Print Loop). It owns all terminal I/O for built-in
 * commands: commands return a {@link CommandResult} and this class prints it.
 */
public final class Shell {

    private final String prompt;
    private final ShellContext context;
    private final CommandParser parser;
    private final CommandExecutor executor;
    private final BufferedReader in;
    private final PrintStream out;
    private final PrintStream err;

    public Shell(String prompt, ShellContext context, CommandParser parser, CommandExecutor executor,
                 BufferedReader in, PrintStream out, PrintStream err) {
        this.prompt = prompt;
        this.context = context;
        this.parser = parser;
        this.executor = executor;
        this.in = in;
        this.out = out;
        this.err = err;
    }

    /**
     * Runs the loop until the {@code exit} built-in is used or input ends (Ctrl+D).
     *
     * @return the exit code the program should terminate with
     */
    public int run() {
        while (!context.isExitRequested()) {
            out.print(prompt);
            out.flush(); // the prompt has no newline, so it must be flushed explicitly

            String line;
            try {
                line = in.readLine();
            } catch (IOException e) {
                err.println("shell: cannot read input: " + e.getMessage());
                return 1;
            }

            if (line == null) { // end of input
                if (!prompt.isEmpty()) {
                    out.println(); // leave the terminal on a fresh line
                }
                return context.getLastExitCode();
            }
            handleLine(line);
        }
        return context.getExitCode();
    }

    private void handleLine(String line) {
        String input = line.strip();
        if (input.isEmpty()) {
            return;
        }
        context.getHistoryManager().add(input);

        CommandResult result;
        try {
            ParsedCommand command = parser.parse(input);
            result = executor.execute(command, context);
        } catch (CommandParseException e) {
            result = CommandResult.error("shell: " + e.getMessage(), 2);
        } catch (RuntimeException e) {
            // A bug in one command must never kill the shell: report it and show the prompt again.
            result = CommandResult.error("shell: internal error: " + e, 1);
        }

        render(result);
        context.setLastExitCode(result.exitCode());
    }

    private void render(CommandResult result) {
        if (result.hasOutput()) {
            out.println(result.output());
        }
        if (result.hasError()) {
            err.println(result.error());
        }
        out.flush();
        err.flush();
    }
}
