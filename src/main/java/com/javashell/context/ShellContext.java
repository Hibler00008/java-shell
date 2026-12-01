package com.javashell.context;

import java.nio.file.Path;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * All mutable state of one shell session, passed to every command.
 *
 * <p>The JVM cannot change its own working directory, so the "current directory"
 * lives here and is applied explicitly to every child process. The same applies
 * to environment variables: this class owns a private copy.
 */
public final class ShellContext {

    private Path currentDirectory;
    private final Map<String, String> environment;
    private final HistoryManager historyManager;
    private int lastExitCode;
    private boolean exitRequested;
    private int exitCode;

    /** Starts in the JVM's working directory with a copy of the real environment. */
    public ShellContext(HistoryManager historyManager) {
        this(historyManager, Path.of(""), System.getenv());
    }

    public ShellContext(HistoryManager historyManager, Path startDirectory, Map<String, String> environment) {
        this.historyManager = Objects.requireNonNull(historyManager, "historyManager");
        this.currentDirectory = startDirectory.toAbsolutePath().normalize();
        this.environment = new HashMap<>(environment);
        this.environment.put("PWD", currentDirectory.toString());
    }

    // ----- working directory -----

    public Path getCurrentDirectory() {
        return currentDirectory;
    }

    /** Changes the shell's directory and keeps the {@code PWD} variable in sync for child processes. */
    public void setCurrentDirectory(Path directory) {
        this.currentDirectory = directory.toAbsolutePath().normalize();
        this.environment.put("PWD", currentDirectory.toString());
    }

    /** Resolves a user-typed path against the shell's current directory (not the JVM's). */
    public Path resolvePath(String path) {
        Path candidate = Path.of(path);
        Path resolved = candidate.isAbsolute() ? candidate : currentDirectory.resolve(candidate);
        return resolved.normalize();
    }

    // ----- environment variables -----

    /** @return a read-only view of the environment handed to child processes */
    public Map<String, String> getEnvironment() {
        return Collections.unmodifiableMap(environment);
    }

    public Optional<String> getEnvironmentVariable(String name) {
        return Optional.ofNullable(environment.get(name));
    }

    public void setEnvironmentVariable(String name, String value) {
        environment.put(name, value);
    }

    // ----- history -----

    public HistoryManager getHistoryManager() {
        return historyManager;
    }

    // ----- exit status handling -----

    /** Exit code of the most recently executed command (like {@code $?} in bash). */
    public int getLastExitCode() {
        return lastExitCode;
    }

    public void setLastExitCode(int lastExitCode) {
        this.lastExitCode = lastExitCode;
    }

    public void requestExit(int exitCode) {
        this.exitRequested = true;
        this.exitCode = exitCode;
    }

    public boolean isExitRequested() {
        return exitRequested;
    }

    public int getExitCode() {
        return exitCode;
    }
}
