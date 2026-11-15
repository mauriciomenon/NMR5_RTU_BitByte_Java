#!/usr/bin/env bash
set -euo pipefail

# Debian/Ubuntu DEB packaging using jpackage.
# Usage: APP_NAME=nmr5-rtu-bitbyte-java VERSION=<version> JAR_DIR=build/libs MAIN_CLASS=bitbyte.MyJFrame MAIN_JAR=nmr5-rtu-bitbyte-java-<version>.jar DEST=build/native/deb ICON=process-icon1.png PACKAGE_NAME=nmr5-rtu-bitbyte-java bash scripts/jpackage-deb.sh

source "$(dirname "$0")/jpackage-unix-common.sh"
resolve_package_metadata

PACKAGE_NAME="${PACKAGE_NAME:-}"
ARCH="${ARCH:-}"
DEST="${DEST:-}"
ICON="${ICON:-}"

if [[ -z "${ARCH}" ]]; then
  if command -v dpkg >/dev/null 2>&1; then
    ARCH="$(dpkg --print-architecture)"
  else
    ARCH="$(uname -m)"
  fi
fi

final="${DEST}/${APP_NAME}-${VERSION}-debian-${ARCH}.deb"
run_jpackage_unix deb "${PACKAGE_NAME}" png "${final}" "${APP_NAME} converter"
