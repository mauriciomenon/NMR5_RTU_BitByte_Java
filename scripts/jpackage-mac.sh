#!/usr/bin/env bash
set -euo pipefail

# macOS DMG packaging using jpackage.
# Usage: VERSION=1.9.3 MAIN_JAR=BiByte-1.9.3.jar bash scripts/jpackage-mac.sh

VERSION="${VERSION:-1.9.3}"
APP_NAME="${APP_NAME:-BiByte}"
MAIN_CLASS="${MAIN_CLASS:-bitbyte.MyJFrame}"
JAR_DIR="${JAR_DIR:-build/libs}"
MAIN_JAR="${MAIN_JAR:-${APP_NAME}-${VERSION}.jar}"
ARCH="${ARCH:-$(uname -m)}"
DEST="${DEST:-out/mac}"
ICON="${ICON:-}"

mkdir -p "${DEST}"
work_dir="$(mktemp -d)"
trap 'rm -rf "${work_dir}"' EXIT

if [[ ! -f "${JAR_DIR}/${MAIN_JAR}" ]]; then
  echo "Main JAR not found: ${JAR_DIR}/${MAIN_JAR}" >&2
  exit 1
fi

if ! command -v jpackage >/dev/null 2>&1; then
  echo "jpackage not found in PATH" >&2
  exit 1
fi

args=(
  --type dmg
  --name "${APP_NAME}"
  --app-version "${VERSION}"
  --input "${JAR_DIR}"
  --main-jar "${MAIN_JAR}"
  --main-class "${MAIN_CLASS}"
  --dest "${work_dir}"
)

if [[ -n "${ICON}" && -f "${ICON}" ]]; then
  if [[ "${ICON}" == *.icns ]]; then
    args+=(--icon "${ICON}")
  else
    echo "Skipping macOS icon because it is not .icns: ${ICON}" >&2
  fi
fi

final="${DEST}/${APP_NAME}-${VERSION}-macos-${ARCH}.dmg"
rm -f "${final}"

jpackage "${args[@]}"

generated="$(find "${work_dir}" -maxdepth 1 -type f -name '*.dmg' -print | sort | tail -n 1)"

if [[ -z "${generated}" ]]; then
  echo "No DMG generated in temporary package directory: ${work_dir}" >&2
  exit 1
fi

mv -f "${generated}" "${final}"
echo "DMG created: ${final}"
