#!/usr/bin/env bash
set -euo pipefail

# macOS DMG packaging using jpackage.
# Usage: VERSION=<version> MAIN_CLASS=bitbyte.MyJFrame MAIN_JAR=BiByte-<version>.jar bash scripts/jpackage-mac.sh

source "$(dirname "$0")/jpackage-unix-common.sh"
resolve_package_metadata

ARCH="${ARCH:-$(uname -m)}"
DEST="${DEST:-build/native/mac}"
ICON="${ICON:-}"

validate_artifact_name_part ARCH "${ARCH}"
validate_output_root DEST "${DEST}"

final="${DEST}/${APP_NAME}-${VERSION}-macos-${ARCH}.dmg"
run_jpackage_unix dmg "${APP_NAME}" icns "${final}"
