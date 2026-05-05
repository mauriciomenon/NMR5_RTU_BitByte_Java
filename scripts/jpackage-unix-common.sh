#!/usr/bin/env bash

fail_package() {
  echo "$1" >&2
  exit 1
}

validate_artifact_name_part() {
  local name="$1"
  local value="$2"

  if [[ -z "${value}" ]]; then
    fail_package "${name} is empty"
  fi
  if [[ "${value}" == *"/"* || "${value}" == *"\\"* || "${value}" == *".."* ]]; then
    fail_package "${name} must not contain path separators or '..': ${value}"
  fi
  if [[ ! "${value}" =~ ^[A-Za-z0-9._+-]+$ ]]; then
    fail_package "${name} contains unsupported characters: ${value}"
  fi
}

validate_main_class() {
  if [[ ! "$1" =~ ^[A-Za-z_][A-Za-z0-9_]*(\.[A-Za-z_][A-Za-z0-9_]*)*$ ]]; then
    fail_package "MAIN_CLASS contains unsupported characters: $1"
  fi
}

validate_main_jar() {
  validate_artifact_name_part MAIN_JAR "$1"
  if [[ "$1" != *.jar ]]; then
    fail_package "MAIN_JAR must end with .jar: $1"
  fi
}

validate_output_root() {
  local name="$1"
  local value="$2"

  if [[ -z "${value}" || "${value}" == "/" || "${value}" == "." ]]; then
    fail_package "${name} must be a non-root output directory"
  fi
  case "${value}" in
    ..|../*|*/..|*/../*)
      fail_package "${name} must not contain '..' path components: ${value}"
      ;;
  esac
}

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

  validate_artifact_name_part VERSION "${VERSION}"
  validate_artifact_name_part APP_NAME "${APP_NAME}"
  validate_main_class "${MAIN_CLASS}"
  validate_main_jar "${MAIN_JAR}"
}

run_jpackage_unix() {
  local package_type="$1"
  local package_name="$2"
  local icon_extension="$3"
  local final="$4"
  local description="${5:-}"

  validate_artifact_name_part package_type "${package_type}"
  validate_artifact_name_part package_name "${package_name}"
  validate_output_root DEST "${DEST}"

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

  if [[ -n "${ICON}" && -f "${ICON}" ]]; then
    if [[ "${ICON}" == *".${icon_extension}" ]]; then
      args+=(--icon "${ICON}")
    else
      echo "Skipping ${package_type} icon because it is not .${icon_extension}: ${ICON}" >&2
    fi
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
