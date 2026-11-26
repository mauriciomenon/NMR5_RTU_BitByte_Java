#!/usr/bin/env bash
set -Eeuo pipefail

# Build a minimal portable JRE (macOS/Linux) for jpackage.
# Output: $DEST (default build/native/<os>/jre). DEST must not exist yet.
# Usage: JAVA_HOME=/usr/lib/jvm/java-25-openjdk-amd64 bash scripts/jlink-unix.sh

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

JLINK="$JAVA_HOME/bin/jlink"
[[ -x "$JLINK" ]] || { echo "jlink not found at $JLINK (JAVA_HOME must point to a JDK)" >&2; exit 1; }

OS="$(uname -s | tr '[:upper:]' '[:lower:]')"
DEST="${DEST:-build/native/${OS}/jre}"
validate_jlink_dest "${DEST}"

if [[ -e "${DEST}" ]]; then
  echo "DEST already exists; remove it or choose another DEST: ${DEST}" >&2
  exit 1
fi
mkdir -p "$(dirname "$DEST")"

# Module set reported by jdeps for the app jar. No --module-path: jlink uses $JAVA_HOME/jmods when
# present, otherwise links from the run-time image.
MODULES="java.base,java.desktop,java.logging,java.prefs"

"$JLINK" \
  --add-modules "$MODULES" \
  --no-header-files \
  --no-man-pages \
  --strip-debug \
  --compress=zip-6 \
  --output "$DEST"

# Debian's JDK ships detached debug info (libjvm.debuginfo ~700 MB) that jlink keeps; not needed at runtime.
find "$DEST" -name '*.debuginfo' -delete

echo "Portable JRE created at $DEST"
