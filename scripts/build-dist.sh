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
  macos) gradle_task=packageMacDist ;;
  *) echo "Usage: $0 <debian|macos> <amd64|arm64>" >&2; exit 2 ;;
esac
if [[ "$host_os" != "$os" || "$host_arch" != "$arch" ]]; then
  echo "This shortcut builds on ${os} ${arch} only (host: ${host_os} ${host_arch}). No cross builds." >&2
  exit 2
fi

repo="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$repo"
dist="${repo}/dist/${os}/${arch}"
stage_rel="dist/.stage/${os}-${arch}"

# WSL on the Windows checkout (/mnt/c, also through a symlink) would mix .tools/.gradle/build/dist with the
# Windows build (both use .tools/jdk-<version>), and DrvFs shows every file as 777, which dpkg-deb rejects.
if [[ "$host_os" == debian ]]; then
  case "$(stat -f -c %T "$repo")" in
    v9fs | 9p | drvfs)
      echo "$(pwd -P) is on a Windows drive. Build from a clone on the Linux disk:" >&2
      echo "  git clone <repo-url> ~/<dir> && cd ~/<dir> && ./build_${os}_${arch}.sh" >&2
      exit 2
      ;;
  esac
fi

# Release products come only from committed sources, so the printed commit names exactly what was packaged.
if git rev-parse --git-dir >/dev/null 2>&1; then
  if [[ -n "$(git status --porcelain --untracked-files=no)" ]]; then
    echo "Uncommitted changes; commit or stash them before building release products:" >&2
    git status --short --untracked-files=no >&2
    exit 2
  fi
  echo "Source: $(git describe --tags --always) ($(git rev-parse HEAD))"
fi
# Build number and UTC date shown in About (jar manifest); without git the app shows "build dev".
stamp=()
if git rev-parse --git-dir >/dev/null 2>&1; then
  build_number="$(git rev-list --count HEAD)"
  build_date="$(date -u +%Y-%m-%d)"
  stamp=("-PbuildNumber=${build_number}" "-PbuildDate=${build_date}")
  echo "Build: ${build_number} (${build_date})"
fi

# Pinned tools (tools/versions.env): exports JAVA_HOME of the repo-local JDK, exit 3 when a manual step is needed.
# shellcheck source=scripts/bootstrap-tools.sh
source "${repo}/scripts/bootstrap-tools.sh"
bootstrap_tools "$repo" "$os" "$arch"

# Clean intermediates only. dist/<os>/<arch> is replaced only after build, tests and packaging pass;
# build/release/ holds collected release products and is never touched.
clean_intermediates() {
  rm -rf -- "$stage_rel" .gradle
  if [[ -d build ]]; then
    find build -mindepth 1 -maxdepth 1 ! -name release -exec rm -rf -- {} +
  fi
}
clean_intermediates

# auto-detect off: the toolchain can only be the bootstrap JDK that runs Gradle, never another JDK of this machine.
bash ./gradlew --no-daemon -Dorg.gradle.java.installations.auto-detect=false build "$gradle_task" "-PdistDir=${stage_rel}" ${stamp[@]+"${stamp[@]}"}

[[ -n "$(find "$stage_rel" -maxdepth 1 -type f -print -quit)" ]] || { echo "No products found in ${stage_rel}" >&2; exit 1; }
rm -rf -- "$dist"
mkdir -p "$(dirname "$dist")"
mv -- "$stage_rel" "$dist"
rmdir dist/.stage 2>/dev/null || true
# The products are in dist/ now: leave no intermediates in the tree (build/ stays only when it holds release/).
clean_intermediates
rmdir build 2>/dev/null || true
echo "Products in ${dist}:"
(cd "$dist" && du -h -- *)
