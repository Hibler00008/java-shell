package com.javashell;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * Program entry point. Connects the shell to the real terminal streams and
 * turns the shell's exit code into the JVM's exit status.
 */
public final class Main {

    private static final String DEFAULT_PROMPT = "$ ";
    private static final String NO_PROMPT_FLAG = "--no-prompt";

    private Main() {
    }

    public static void main(String[] args) throws IOException {
        boolean validArgs = args.length == 0 || (args.length == 1 && args[0].equals(NO_PROMPT_FLAG));
        if (!validArgs) {
            System.err.println("Usage: java com.javashell.Main [" + NO_PROMPT_FLAG + "]");
            System.exit(2);
        }
        String prompt = args.length == 1 ? "" : DEFAULT_PROMPT;

        int exitCode;
        try (BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
            Shell shell = ShellFactory.create(prompt, in, System.out, System.err);
            exitCode = shell.run();
        }
        System.exit(exitCode);
    }
}
