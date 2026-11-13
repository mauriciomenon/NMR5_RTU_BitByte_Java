#!/usr/bin/env bash
# Bootstrap step of the root shortcuts. Sourced by build-dist.sh, then: bootstrap_tools <repo> <debian|macos> <arch>
# Resolves every build tool from the pinned manifest tools/versions.env, prints the path + version of each
# (build log = provenance) and exports JAVA_HOME for this process only. Downloads go to <repo>/.tools/
# (gitignored); nothing is installed or changed globally. Exit 3 = a manual step is needed (command is printed).

bootstrap_stop() {
  printf '%s\n' "$@" >&2
  exit 3
}

bootstrap_tools() {
  local repo="$1" os="$2" arch="$3"
  # shellcheck source=tools/versions.env
  source "${repo}/tools/versions.env"

  if [[ "$os" == debian ]]; then
    local missing=() tool
    for tool in zip fakeroot dpkg-deb tar sha256sum; do
      command -v "$tool" >/dev/null 2>&1 || missing+=("$tool")
    done
    if ((${#missing[@]})); then
      bootstrap_stop "Missing system tools: ${missing[*]}. Run:" "  sudo apt install zip fakeroot dpkg tar coreutils"
    fi
    for tool in zip fakeroot dpkg; do
      echo "[bootstrap] ${tool}: $(command -v "${tool/dpkg/dpkg-deb}") $(dpkg-query -W -f='${Version}' "$tool")"
    done

    local jdk="${repo}/.tools/jdk-${JDK_VERSION}"
    if [[ ! -x "${jdk}/bin/java" ]]; then
      local url_var="JDK_LINUX_${arch^^}_URL" sha_var="JDK_LINUX_${arch^^}_SHA256"
      local fetch
      if command -v curl >/dev/null 2>&1; then
        fetch=(curl -fsSL --retry 3 -o)
      elif command -v wget >/dev/null 2>&1; then
        fetch=(wget -q -O)
      else
        bootstrap_stop "curl or wget is needed to download the JDK. Run:" "  sudo apt install curl"
      fi
      mkdir -p "${repo}/.tools"
      # Leftovers of an interrupted download; the final directory only appears after a verified unpack.
      rm -rf -- "${repo}"/.tools/jdk-download.*
      local tmp
      tmp="$(mktemp -d "${repo}/.tools/jdk-download.XXXXXX")"
      echo "[bootstrap] downloading Temurin JDK ${JDK_VERSION}: ${!url_var}"
      "${fetch[@]}" "${tmp}/jdk.tar.gz" "${!url_var}"
      if ! echo "${!sha_var}  ${tmp}/jdk.tar.gz" | sha256sum -c -; then
        echo "SHA-256 mismatch for the JDK download (expected ${!sha_var} from tools/versions.env)" >&2
        exit 1
      fi
      tar -xzf "${tmp}/jdk.tar.gz" -C "$tmp"
      mv -- "${tmp}/jdk-${JDK_VERSION}" "$jdk"
      rm -rf -- "$tmp"
    fi
    export JAVA_HOME="$jdk"
  fi

  # No pinned archive for this OS (macOS), or the cached copy: the JDK must report exactly the pinned build.
  local reported=""
  if [[ -n "${JAVA_HOME:-}" && -x "${JAVA_HOME}/bin/java" ]]; then
    reported="$("${JAVA_HOME}/bin/java" --version | sed -n '2p')"
  fi
  if [[ "$reported" != *"(build ${JDK_VERSION}"[-\)]* ]]; then
    local fix="brew install --cask temurin@25 && export JAVA_HOME=\"\$(/usr/libexec/java_home -v 25)\""
    [[ "$os" == debian ]] && fix="rm -rf '${JAVA_HOME}' (broken cached copy; the next run downloads it again)"
    bootstrap_stop "JDK ${JDK_VERSION} not found (JAVA_HOME='${JAVA_HOME:-}' reports '${reported}'). Run:" \
      "  ${fix}" "The build needs exactly ${JDK_VERSION} (tools/versions.env)."
  fi
  echo "[bootstrap] jdk: ${JAVA_HOME} ${reported}"
  echo "[bootstrap] gradle wrapper: ${GRADLE_VERSION} sha256 ${GRADLE_SHA256} (verified by the wrapper on download)"
  bash "${repo}/gradlew" --version
}
