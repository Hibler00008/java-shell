# Java Shell

A small Linux shell written in Java 21 with no third-party dependencies.
It reads commands, runs built-ins in-process, finds other programs on `PATH`,
launches them as child processes and keeps its own state (directory,
environment, history).

## Requirements
* Linux
* JDK 21 or newer (`javac -version`)

## Build, run, test
```bash
./build.sh              # compile into ./out
./run.sh                # start the shell in your current directory
./run.sh --no-prompt    # same, without the "$ " prompt (handy for scripts)
./test.sh               # build, run the unit tests, run the end-to-end smoke test
```

Built-ins: `cd`, `pwd`, `echo`, `exit`, `history`, `export`, `type`, `help`.
Everything else (`ls`, `cat`, `grep`, `javac`, ...) is looked up in `PATH`.

See the separate project documentation for architecture, design decisions and
sample sessions.
