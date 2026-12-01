#!/usr/bin/env bash
# End-to-end test: feeds a script to the real program and checks what it prints.
set -uo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
[ -d "$ROOT/out" ] || "$ROOT/build.sh" >/dev/null

OUTPUT="$("$ROOT/run.sh" --no-prompt 2>&1 <<'SCRIPT'
echo hello   world
echo "hello   world"
cd /usr/bin
pwd
type cd
type ls
nosuchcmd
export GREETING="hi there"
printenv GREETING
sh -c "exit 3"
history 3
exit 7
SCRIPT
)"
STATUS=$?

echo "$OUTPUT"
echo "-----"

failures=0
expect() {
    if grep -qF -- "$1" <<<"$OUTPUT"; then
        echo "PASS  output contains: $1"
    else
        echo "FAIL  output missing:  $1"; failures=$((failures + 1))
    fi
}
expect "hello world"
expect "hello   world"
expect "/usr/bin"
expect "cd is a shell builtin"
expect "ls is /"
expect "nosuchcmd: command not found"
expect "hi there"
expect "   11  history 3"

if [ "$STATUS" -eq 7 ]; then echo "PASS  exit status is 7"; else echo "FAIL  exit status is $STATUS (expected 7)"; failures=$((failures + 1)); fi

[ "$failures" -eq 0 ] && echo "Smoke test passed" || { echo "$failures smoke check(s) failed"; exit 1; }
