#!/usr/bin/env bash
set -euo pipefail

# macOS DMG packaging using jpackage.
# Usage: APP_NAME=nmr5-rtu-bitbyte-java VERSION=<version> JAR_DIR=build/libs MAIN_CLASS=bitbyte.MyJFrame MAIN_JAR=nmr5-rtu-bitbyte-java-<version>.jar DEST=build/native/mac ICON=process-icon1.icns bash scripts/jpackage-mac.sh

source "$(dirname "$0")/jpackage-unix-common.sh"
resolve_package_metadata

ARCH="${ARCH:-$(uname -m)}"
DEST="${DEST:-}"
ICON="${ICON:-}"

final="${DEST}/${APP_NAME}-${VERSION}-macos-${ARCH}.dmg"
run_jpackage_unix dmg "${APP_NAME}" icns "${final}"
