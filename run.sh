#!/usr/bin/env bash
# Starts the shell in the directory you launched it from. Pass --no-prompt to hide the "$ " prompt.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
[ -d "$ROOT/out" ] || "$ROOT/build.sh" >&2
exec java -cp "$ROOT/out" com.javashell.Main "$@"
