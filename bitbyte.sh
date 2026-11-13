#!/usr/bin/env bash
# BitByte Launcher -- Linux/macOS/WSLg
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
JAR_FILE="${SCRIPT_DIR}/build/libs/BitByte-7.0.0.jar"

# Detect JAR if version changed
if [ ! -f "$JAR_FILE" ]; then
    JAR_FILE=$(ls "${SCRIPT_DIR}/build/libs/BitByte-"*.jar 2>/dev/null | sort -V | tail -1)
fi

if [ -z "$JAR_FILE" ] || [ ! -f "$JAR_FILE" ]; then
    echo "JAR not found. Run 'gradle build' first."
    exit 1
fi

# WSLg cursor fix
export XCURSOR_THEME=${XCURSOR_THEME:-breeze}
export XCURSOR_SIZE=${XCURSOR_SIZE:-24}

# Use JAVA_HOME or system java
JAVA_CMD="${JAVA_HOME:-}/bin/java"
if ! command -v "$JAVA_CMD" &>/dev/null; then
    JAVA_CMD="java"
fi

exec "$JAVA_CMD" -jar "$JAR_FILE" "$@"
