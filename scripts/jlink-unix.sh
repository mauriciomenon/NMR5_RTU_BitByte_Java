#!/usr/bin/env bash
set -euo pipefail

# Build a portable JRE (macOS/Linux) for Launch4j/jpackage.
# Output: build/native/<os>/jre (auto-detected)
# Usage: JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-25.jdk/Contents/Home bash scripts/jlink-unix.sh

if [[ -z "${JAVA_HOME:-}" ]]; then
  echo "JAVA_HOME not set" >&2; exit 1
fi

validate_jlink_dest() {
  local value="$1"

  if [[ -z "${value}" || "${value}" == "/" || "${value}" == "." ]]; then
    echo "DEST must be a non-root output directory" >&2
    exit 1
  fi
  case "${value}" in
    ..|../*|*/..|*/../*)
      echo "DEST must not contain '..' path components: ${value}" >&2
      exit 1
      ;;
  esac
}

JMODS="$JAVA_HOME/jmods"
[[ -d "$JMODS" ]] || { echo "jmods not found at $JMODS" >&2; exit 1; }

OS="$(uname -s | tr '[:upper:]' '[:lower:]')"
DEST="${DEST:-build/native/${OS}/jre}"
validate_jlink_dest "${DEST}"

if [[ -e "${DEST}" ]]; then
  echo "DEST already exists; remove it or choose another DEST: ${DEST}" >&2
  exit 1
fi
mkdir -p "$(dirname "$DEST")"

MODULES="java.base,java.datatransfer,java.desktop,java.logging,java.xml,java.prefs,java.naming,jdk.unsupported"

jlink \
  --module-path "$JMODS" \
  --add-modules "$MODULES" \
  --no-header-files \
  --no-man-pages \
  --strip-debug \
  --compress=zip-6 \
  --output "$DEST"

echo "Portable JRE created at $DEST"
