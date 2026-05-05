#!/usr/bin/env bash

fail_package() {
  echo "$1" >&2
  exit 1
}

run_package_validator() {
  local mode="$1"
  local package_type="$2"
  local icon_extension="$3"
  local validator_dir
  local validator

  validator_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
  validator="${validator_dir}/ValidatePackageEnv.java"
  if [[ ! -f "${validator}" ]]; then
    fail_package "Packaging validator not found: ${validator}"
  fi
  java "${validator}" "${mode}" "${package_type}" "${icon_extension}"
}

resolve_package_metadata() {
  VERSION="${VERSION:-}"
  APP_NAME="${APP_NAME:-}"
  MAIN_CLASS="${MAIN_CLASS:-}"
  JAR_DIR="${JAR_DIR:-}"
  MAIN_JAR="${MAIN_JAR:-}"
}

run_jpackage_unix() {
  local package_type="$1"
  local package_name="$2"
  local icon_extension="$3"
  local final="$4"
  local description="${5:-}"

  PACKAGE_NAME="${package_name}"
  run_package_validator jpackage "${package_type}" "${icon_extension}"

  mkdir -p "${DEST}"
  work_dir="$(mktemp -d)"
  trap 'rm -rf -- "${work_dir}"' EXIT

  if [[ ! -f "${JAR_DIR}/${MAIN_JAR}" ]]; then
    fail_package "Main JAR not found: ${JAR_DIR}/${MAIN_JAR}"
  fi

  if ! command -v jpackage >/dev/null 2>&1; then
    fail_package "jpackage not found in PATH"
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

  if [[ -n "${ICON}" ]]; then
    args+=(--icon "${ICON}")
  fi

  rm -f -- "${final}"
  jpackage "${args[@]}"

  generated="$(find "${work_dir}" -maxdepth 1 -type f -name "*.${package_type}" -print | sort | tail -n 1)"
  if [[ -z "${generated}" ]]; then
    fail_package "No ${package_type^^} generated in temporary package directory: ${work_dir}"
  fi

  mv -f -- "${generated}" "${final}"
  echo "${package_type^^} created: ${final}"
}
