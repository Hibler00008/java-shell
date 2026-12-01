package com.javashell.executor;

import com.javashell.context.ShellContext;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Finds the executable file a command name refers to, the way a real shell does:
 * a name containing {@code /} is a path; any other name is searched for in each
 * directory listed in the shell's {@code PATH} variable, left to right.
 */
public final class PathResolver {

    public Optional<Path> resolve(String name, ShellContext context) {
        if (name.isEmpty()) {
            return Optional.empty();
        }

        if (name.indexOf('/') >= 0) { // e.g. ./run.sh or /usr/bin/ls: no PATH search
            Path candidate = context.resolvePath(name);
            return isExecutableFile(candidate) ? Optional.of(candidate) : Optional.empty();
        }

        String pathVariable = context.getEnvironmentVariable("PATH").orElse("");
        for (String directory : pathVariable.split(Pattern.quote(File.pathSeparator))) {
            if (directory.isEmpty()) {
                continue;
            }
            try {
                Path candidate = context.resolvePath(directory).resolve(name);
                if (isExecutableFile(candidate)) {
                    return Optional.of(candidate);
                }
            } catch (InvalidPathException ignored) {
                // a malformed PATH entry is skipped, like a missing directory
            }
        }
        return Optional.empty();
    }

    private static boolean isExecutableFile(Path path) {
        return Files.isRegularFile(path) && Files.isExecutable(path);
    }
}
