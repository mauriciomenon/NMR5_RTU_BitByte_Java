#!/usr/bin/env bash
set -euo pipefail

# Debian/Ubuntu DEB packaging using jpackage.
# Usage: VERSION=<version> MAIN_CLASS=bitbyte.MyJFrame MAIN_JAR=BiByte-<version>.jar bash scripts/jpackage-deb.sh

source "$(dirname "$0")/jpackage-unix-common.sh"
resolve_package_metadata

PACKAGE_NAME="${PACKAGE_NAME:-bibyte}"
ARCH="${ARCH:-}"
DEST="${DEST:-build/native/deb}"
ICON="${ICON:-}"

if [[ -z "${ARCH}" ]]; then
  if command -v dpkg >/dev/null 2>&1; then
    ARCH="$(dpkg --print-architecture)"
  else
    ARCH="$(uname -m)"
  fi
fi

validate_artifact_name_part PACKAGE_NAME "${PACKAGE_NAME}"
validate_artifact_name_part ARCH "${ARCH}"
validate_output_root DEST "${DEST}"

final="${DEST}/${APP_NAME}-${VERSION}-debian-${ARCH}.deb"
run_jpackage_unix deb "${PACKAGE_NAME}" png "${final}" "${APP_NAME} converter"
