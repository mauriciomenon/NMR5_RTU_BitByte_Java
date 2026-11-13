#!/usr/bin/env bash
# Shared body of the root shortcuts build_<os>_<arch>.sh: host check, clean, build + tests, all distributables.
# Usage: build-dist.sh <debian|macos> <amd64|arm64>
set -Eeuo pipefail

os="${1:-}"
arch="${2:-}"
case "$(uname -m)" in
  x86_64|amd64) host_arch=amd64 ;;
  aarch64|arm64) host_arch=arm64 ;;
  *) host_arch="$(uname -m)" ;;
esac
host_os="$(uname -s)"
if [[ "$host_os" == Linux && -r /etc/os-release ]] && grep -Eq '^ID(_LIKE)?=.*debian' /etc/os-release; then
  host_os=debian
elif [[ "$host_os" == Darwin ]]; then
  host_os=macos
fi
case "$os" in
  debian) gradle_task=packageDebianDist ;;
  macos) gradle_task=packageMacDmg ;;
  *) echo "Usage: $0 <debian|macos> <amd64|arm64>" >&2; exit 2 ;;
esac
if [[ "$host_os" != "$os" || "$host_arch" != "$arch" ]]; then
  echo "This shortcut builds on ${os} ${arch} only (host: ${host_os} ${host_arch}). No cross builds." >&2
  exit 2
fi

repo="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$repo"
dist="${repo}/dist/${os}/${arch}"

# Pinned tools (tools/versions.env): exports JAVA_HOME of the repo-local JDK, exit 3 when a manual step is needed.
# shellcheck source=scripts/bootstrap-tools.sh
source "${repo}/scripts/bootstrap-tools.sh"
bootstrap_tools "$repo" "$os" "$arch"

# Clean intermediates only. build/release/ holds collected release products and is never touched.
rm -rf -- "$dist" .gradle
if [[ -d build ]]; then
  find build -mindepth 1 -maxdepth 1 ! -name release -exec rm -rf -- {} +
fi

# auto-detect off: the toolchain can only be the bootstrap JDK that runs Gradle, never another JDK of this machine.
bash ./gradlew --no-daemon -Dorg.gradle.java.installations.auto-detect=false build "$gradle_task"

if [[ "$os" == macos ]]; then
  # packageMacDmg writes to build/native; the shortcut contract is dist/<os>/<arch>/.
  mkdir -p "$dist"
  cp -f -- build/native/mac/"$arch"/*.dmg build/libs/*.jar "$dist/"
fi

[[ -n "$(find "$dist" -maxdepth 1 -type f -print -quit)" ]] || { echo "No products found in ${dist}" >&2; exit 1; }
echo "Products in ${dist}:"
(cd "$dist" && du -h -- *)
