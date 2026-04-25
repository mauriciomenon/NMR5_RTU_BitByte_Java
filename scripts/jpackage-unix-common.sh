#!/usr/bin/env bash

resolve_package_metadata() {
  VERSION="${VERSION:-}"
  APP_NAME="${APP_NAME:-BiByte}"
  MAIN_CLASS="${MAIN_CLASS:-}"
  JAR_DIR="${JAR_DIR:-build/libs}"
  MAIN_JAR="${MAIN_JAR:-${APP_NAME}-${VERSION}.jar}"

  if [[ -z "${VERSION}" || -z "${MAIN_CLASS}" ]]; then
    echo "Missing VERSION/main class. Run through Gradle or set VERSION and MAIN_CLASS." >&2
    exit 1
  fi
}

run_jpackage_unix() {
  local package_type="$1"
  local package_name="$2"
  local icon_extension="$3"
  local final="$4"
  local description="${5:-}"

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
    --type "${package_type}"
    --name "${package_name}"
    --app-version "${VERSION}"
    --input "${JAR_DIR}"
    --main-jar "${MAIN_JAR}"
    --main-class "${MAIN_CLASS}"
    --dest "${work_dir}"
  )

  if [[ -n "${description}" ]]; then
    args+=(--description "${description}")
  fi

  if [[ -n "${ICON}" && -f "${ICON}" ]]; then
    if [[ "${ICON}" == *".${icon_extension}" ]]; then
      args+=(--icon "${ICON}")
    else
      echo "Skipping ${package_type} icon because it is not .${icon_extension}: ${ICON}" >&2
    fi
  fi

  rm -f "${final}"
  jpackage "${args[@]}"

  generated="$(find "${work_dir}" -maxdepth 1 -type f -name "*.${package_type}" -print | sort | tail -n 1)"
  if [[ -z "${generated}" ]]; then
    echo "No ${package_type^^} generated in temporary package directory: ${work_dir}" >&2
    exit 1
  fi

  mv -f "${generated}" "${final}"
  echo "${package_type^^} created: ${final}"
}
