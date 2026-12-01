#!/usr/bin/env bash
# Builds the shell, runs the unit/component tests, then the end-to-end smoke test.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
"$ROOT/build.sh"
rm -rf "$ROOT/out-test"
mkdir -p "$ROOT/out-test"
javac --release 21 -Xlint:all -cp "$ROOT/out" -d "$ROOT/out-test" $(find "$ROOT/src/test/java" -name '*.java')
java -cp "$ROOT/out:$ROOT/out-test" com.javashell.ShellTests
echo
"$ROOT/tests/smoke.sh"
