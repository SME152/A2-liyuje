#!/usr/bin/env bash
# Compiles every Java source file into bin/ and optionally runs the program.
# Usage:
#   tools/build.sh          compile only
#   tools/build.sh --run    compile and run

set -euo pipefail

project_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$project_root"

javac_bin="javac"
java_bin="java"
if [ -n "${JAVA_HOME:-}" ] && [ -x "$JAVA_HOME/bin/javac" ]; then
    javac_bin="$JAVA_HOME/bin/javac"
    java_bin="$JAVA_HOME/bin/java"
fi

shopt -s nullglob
sources=(src/*.java)
if [ ${#sources[@]} -eq 0 ]; then
    echo "No Java sources found in src/." >&2
    exit 1
fi

mkdir -p out
"$javac_bin" -encoding UTF-8 -d bin "${sources[@]}"
echo "Compiled ${#sources[@]} source files into bin/."

if [ "${1:-}" = "--run" ]; then
    echo "Running AssignmentTwo..."
    "$java_bin" -cp bin AssignmentTwo
fi
