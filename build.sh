#!/usr/bin/env bash
# Compiles the shell into ./out (requires JDK 21+).
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
rm -rf "$ROOT/out"
mkdir -p "$ROOT/out"
javac --release 21 -Xlint:all -d "$ROOT/out" $(find "$ROOT/src/main/java" -name '*.java')
echo "Build OK -> $ROOT/out"
