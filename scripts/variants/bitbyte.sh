#!/usr/bin/env bash
# NMR5 RTU BitByte (Java) launcher -- Linux/macOS/WSLg
set -euo pipefail

# Repo root: this script lives in scripts/variants/.
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
# Newest built jar (version-aware sort), so a version bump needs no edit here.
JAR_FILE=$(printf '%s\n' "${SCRIPT_DIR}/build/libs/nmr5-rtu-bitbyte-java-"[0-9]*.jar | sort -V | tail -1)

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
