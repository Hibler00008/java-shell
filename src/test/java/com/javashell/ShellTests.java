package com.javashell;

import com.javashell.command.CommandRegistry;
import com.javashell.command.CommandResult;
import com.javashell.command.builtin.CdCommand;
import com.javashell.command.builtin.EchoCommand;
import com.javashell.command.builtin.ExitCommand;
import com.javashell.command.builtin.ExportCommand;
import com.javashell.command.builtin.HistoryCommand;
import com.javashell.command.builtin.PwdCommand;
import com.javashell.command.builtin.TypeCommand;
import com.javashell.context.HistoryManager;
import com.javashell.context.ShellContext;
import com.javashell.executor.CommandExecutor;
import com.javashell.executor.ExternalCommandRunner;
import com.javashell.executor.PathResolver;
import com.javashell.parser.CommandParseException;
import com.javashell.parser.CommandParser;
import com.javashell.parser.ParsedCommand;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Dependency-free test runner (no JUnit needed). Run it with {@code ./test.sh}.
 * Each check prints PASS or FAIL; the process exits with status 1 if any check fails.
 */
public final class ShellTests {

    private static int passed;
    private static int failed;

    public static void main(String[] args) throws Exception {
        Path tmp = Files.createTempDirectory("javashell-test").toRealPath();
        try {
            Files.createDirectory(tmp.resolve("sub"));
            Files.writeString(tmp.resolve("file.txt"), "x");
            Files.writeString(tmp.resolve("marker.txt"), "x");
            Path script = Files.writeString(tmp.resolve("script.sh"), "#!/bin/sh\nexit 0\n");
            script.toFile().setExecutable(true);

            parserTests();
            builtinTests(tmp);
            pathResolverTests(tmp);
            executorTests(tmp);
            endToEndTests(tmp);
        } finally {
            deleteRecursively(tmp);
        }
        System.out.printf("%n%d passed, %d failed%n", passed, failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    // ------------------------------------------------------------------ parser

    private static void parserTests() throws CommandParseException {
        CommandParser parser = new CommandParser();

        ParsedCommand simple = parser.parse("echo hello world");
        checkEquals("parser: command name", "echo", simple.name());
        checkEquals("parser: arguments", List.of("hello", "world"), simple.arguments());
        checkEquals("parser: extra whitespace ignored", List.of("-l"), parser.parse("   ls   -l  ").arguments());
        checkEquals("parser: single quotes keep spaces", List.of("a  b"), parser.parse("echo 'a  b'").arguments());
        checkEquals("parser: double quotes keep spaces", List.of("a  b"), parser.parse("echo \"a  b\"").arguments());
        checkEquals("parser: escaped quote inside double quotes",
                List.of("say \"hi\""), parser.parse("echo \"say \\\"hi\\\"\"").arguments());
        checkEquals("parser: backslash-escaped space", List.of("a b"), parser.parse("echo a\\ b").arguments());
        checkEquals("parser: adjacent quoted parts join", List.of("abc"), parser.parse("echo \"a\"'b'c").arguments());
        checkEquals("parser: empty quotes give an empty argument", List.of(""), parser.parse("echo \"\"").arguments());

        try {
            parser.parse("echo \"oops");
            check("parser: unterminated quote is rejected", false);
        } catch (CommandParseException e) {
            check("parser: unterminated quote is rejected", true);
        }
    }

    // ---------------------------------------------------------------- built-ins

    private static void builtinTests(Path tmp) {
        ShellContext ctx = newContext(tmp);

        CommandResult echo = new EchoCommand().execute(List.of("a", "b"), ctx);
        checkEquals("echo: joins arguments", "a b", echo.output());
        CommandResult emptyEcho = new EchoCommand().execute(List.of(), ctx);
        check("echo: no arguments prints one blank line", emptyEcho.hasOutput() && emptyEcho.output().isEmpty());

        checkEquals("pwd: prints context directory", tmp.toString(),
                new PwdCommand().execute(List.of(), ctx).output());

        CdCommand cd = new CdCommand();
        check("cd: into subdirectory succeeds", cd.execute(List.of("sub"), ctx).exitCode() == 0);
        checkEquals("cd: context directory updated", tmp.resolve("sub"), ctx.getCurrentDirectory());
        checkEquals("cd: PWD variable kept in sync", tmp.resolve("sub").toString(),
                ctx.getEnvironmentVariable("PWD").orElse(""));
        cd.execute(List.of(".."), ctx);
        checkEquals("cd: .. goes back up", tmp, ctx.getCurrentDirectory());

        CommandResult missing = cd.execute(List.of("nope"), ctx);
        checkEquals("cd: missing directory message", "cd: nope: No such file or directory", missing.error());
        checkEquals("cd: failure has exit code 1", 1, missing.exitCode());
        checkEquals("cd: failure leaves directory unchanged", tmp, ctx.getCurrentDirectory());
        checkEquals("cd: file is not a directory", "cd: file.txt: Not a directory",
                cd.execute(List.of("file.txt"), ctx).error());
        cd.execute(List.of("sub"), ctx);
        cd.execute(List.of(), ctx);
        checkEquals("cd: no argument goes to HOME", tmp, ctx.getCurrentDirectory());
        cd.execute(List.of("~/sub"), ctx);
        checkEquals("cd: ~ expands to HOME", tmp.resolve("sub"), ctx.getCurrentDirectory());

        ShellContext envCtx = newContext(tmp);
        ExportCommand export = new ExportCommand();
        check("export: sets a variable", export.execute(List.of("FOO=bar"), envCtx).exitCode() == 0);
        checkEquals("export: value stored", "bar", envCtx.getEnvironmentVariable("FOO").orElse(null));
        export.execute(List.of("X=a=b"), envCtx);
        checkEquals("export: value may contain '='", "a=b", envCtx.getEnvironmentVariable("X").orElse(null));
        check("export: rejects invalid name", export.execute(List.of("BAD-NAME=1"), envCtx).hasError());
        check("export: rejects missing '='", export.execute(List.of("JUSTNAME"), envCtx).hasError());

        ShellContext historyCtx = newContext(tmp);
        List.of("ls", "pwd", "echo hi").forEach(historyCtx.getHistoryManager()::add);
        HistoryCommand history = new HistoryCommand();
        checkEquals("history: full listing is numbered",
                "    1  ls\n    2  pwd\n    3  echo hi", history.execute(List.of(), historyCtx).output());
        checkEquals("history: limit keeps absolute numbers",
                "    2  pwd\n    3  echo hi", history.execute(List.of("2"), historyCtx).output());
        check("history: non-numeric argument rejected", history.execute(List.of("abc"), historyCtx).hasError());

        ShellContext exitCtx = newContext(tmp);
        ExitCommand exit = new ExitCommand();
        check("exit: abc is rejected", exit.execute(List.of("abc"), exitCtx).hasError() && !exitCtx.isExitRequested());
        exit.execute(List.of("3"), exitCtx);
        check("exit: requests exit with code", exitCtx.isExitRequested() && exitCtx.getExitCode() == 3);
        ShellContext wrapCtx = newContext(tmp);
        exit.execute(List.of("300"), wrapCtx);
        checkEquals("exit: code wraps to 8 bits like Linux", 44, wrapCtx.getExitCode());

        CommandRegistry registry = new CommandRegistry();
        registry.register(new EchoCommand());
        PathResolver resolver = new PathResolver();
        TypeCommand type = new TypeCommand(registry, resolver);
        registry.register(type);
        CommandResult typeResult = type.execute(List.of("echo", "sh", "no_such_cmd_xyz"), ctx);
        check("type: reports a built-in", typeResult.output().contains("echo is a shell builtin"));
        check("type: reports an executable path", typeResult.output().contains("sh is /"));
        check("type: reports unknown names on stderr", typeResult.error().equals("type: no_such_cmd_xyz: not found"));
        checkEquals("type: exit code 1 when something is missing", 1, typeResult.exitCode());

        try {
            registry.register(new EchoCommand());
            check("registry: duplicate registration rejected", false);
        } catch (IllegalArgumentException e) {
            check("registry: duplicate registration rejected", true);
        }
    }

    // ------------------------------------------------------------ PATH lookup

    private static void pathResolverTests(Path tmp) {
        PathResolver resolver = new PathResolver();
        ShellContext ctx = newContext(tmp);

        check("path: finds sh on PATH", resolver.resolve("sh", ctx).filter(Path::isAbsolute).isPresent());
        check("path: unknown command not found", resolver.resolve("no_such_cmd_xyz", ctx).isEmpty());
        check("path: ./script.sh resolved against shell cwd", resolver.resolve("./script.sh", ctx).isPresent());
        check("path: non-executable file ignored", resolver.resolve("./file.txt", ctx).isEmpty());

        Map<String, String> env = new HashMap<>();
        env.put("PATH", tmp.toString());
        ShellContext customPath = new ShellContext(new HistoryManager(), tmp, env);
        check("path: honours the shell's own PATH variable", resolver.resolve("script.sh", customPath).isPresent());
        check("path: empty PATH finds nothing", resolver.resolve("sh", new ShellContext(
                new HistoryManager(), tmp, Map.of())).isEmpty());
    }

    // ------------------------------------------------- real child processes

    private static void executorTests(Path tmp) throws CommandParseException {
        CommandParser parser = new CommandParser();
        CommandRegistry registry = new CommandRegistry();
        registry.register(new EchoCommand());
        CommandExecutor executor = new CommandExecutor(registry, new PathResolver(), new ExternalCommandRunner());

        ShellContext ctx = newContext(tmp);
        checkEquals("executor: built-in is run in-process", "hi",
                executor.execute(parser.parse("echo hi"), ctx).output());
        checkEquals("executor: child exit code is returned", 3,
                executor.execute(parser.parse("sh -c 'exit 3'"), ctx).exitCode());

        CommandResult notFound = executor.execute(parser.parse("no_such_cmd_xyz"), ctx);
        checkEquals("executor: unknown command message", "no_such_cmd_xyz: command not found", notFound.error());
        checkEquals("executor: unknown command exit code", 127, notFound.exitCode());

        ctx.setEnvironmentVariable("FOO", "bar");
        checkEquals("executor: child sees exported variable", 0,
                executor.execute(parser.parse("sh -c 'test \"$FOO\" = bar'"), ctx).exitCode());
        checkEquals("executor: child starts in the shell's cwd", 0,
                executor.execute(parser.parse("test -f marker.txt"), ctx).exitCode());
        new CdCommand().execute(List.of("sub"), ctx);
        checkEquals("executor: child follows cd", 1,
                executor.execute(parser.parse("test -f marker.txt"), ctx).exitCode());
    }

    // ------------------------------------------------------- the whole shell

    private record Session(String out, String err, int exitCode) {
    }

    private static void endToEndTests(Path tmp) {
        String input = String.join("\n",
                "echo hello   world",
                "",
                "cd sub",
                "pwd",
                "nosuchcmd",
                "history 2",
                "exit 5") + "\n";
        Session session = runShell("", input, newContext(tmp));
        checkEquals("shell: stdout of the session",
                "hello world\n" + tmp.resolve("sub") + "\n    4  nosuchcmd\n    5  history 2\n", session.out());
        checkEquals("shell: stderr of the session", "nosuchcmd: command not found\n", session.err());
        checkEquals("shell: exit code comes from `exit 5`", 5, session.exitCode());

        Session prompted = runShell("$ ", "echo hi\n", newContext(tmp));
        checkEquals("shell: prompt shown before each read", "$ hi\n$ \n", prompted.out());
        checkEquals("shell: end of input returns last exit code", 0, prompted.exitCode());

        Session failing = runShell("", "nosuchcmd\n", newContext(tmp));
        checkEquals("shell: end of input after failure returns 127", 127, failing.exitCode());

        Session badQuote = runShell("", "echo \"oops\nexit\n", newContext(tmp));
        checkEquals("shell: parse error is reported, shell keeps running",
                "shell: unterminated quoted string\n", badQuote.err());
    }

    private static Session runShell(String prompt, String input, ShellContext context) {
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
        PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8);
        Shell shell = ShellFactory.create(prompt, context, new BufferedReader(new StringReader(input)), out, err);
        int exitCode = shell.run();
        return new Session(outBytes.toString(StandardCharsets.UTF_8), errBytes.toString(StandardCharsets.UTF_8), exitCode);
    }

    // ----------------------------------------------------------------- helpers

    private static ShellContext newContext(Path directory) {
        Map<String, String> env = new HashMap<>();
        env.put("PATH", System.getenv().getOrDefault("PATH", "/usr/bin:/bin"));
        env.put("HOME", directory.toString());
        return new ShellContext(new HistoryManager(), directory, env);
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name);
        }
    }

    private static void checkEquals(String name, Object expected, Object actual) {
        boolean equal = Objects.equals(expected, actual);
        check(name, equal);
        if (!equal) {
            System.out.println("        expected: " + expected);
            System.out.println("        actual:   " + actual);
        }
    }

    private static void deleteRecursively(Path root) throws IOException {
        try (Stream<Path> paths = Files.walk(root)) {
            paths.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
        }
    }
}
