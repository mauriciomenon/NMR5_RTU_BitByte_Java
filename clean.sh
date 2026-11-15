#!/usr/bin/env bash
# "make clean": removes build intermediates (build/ except build/release/, .gradle/, dist/.stage/).
# --dist also removes the products in dist/. .tools/ (pinned JDK downloads) is kept.
set -Eeuo pipefail

repo="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# The Windows checkout under WSL is refused: this would delete the Windows build.
if [[ "$(uname -s)" == Linux ]]; then
  case "$(stat -f -c %T "$repo")" in
    v9fs | 9p | drvfs)
      echo "$(cd "$repo" && pwd -P) is on a Windows drive; run clean.ps1 on Windows instead." >&2
      exit 2
      ;;
  esac
fi

case "${1:-}" in
  "") with_dist=0 ;;
  --dist) with_dist=1 ;;
  *) echo "Usage: $0 [--dist]" >&2; exit 2 ;;
esac

shopt -s nullglob
targets=("$repo/.gradle" "$repo/dist/.stage")
for item in "$repo"/build/* "$repo"/build/.[!.]*; do
  # build/release/ holds collected release products (prepareRelease); kept like the shortcuts do.
  [[ "$(basename "$item")" == release ]] || targets+=("$item")
done
if [[ "$with_dist" == 1 ]]; then
  targets+=("$repo/dist")
fi
for target in "${targets[@]}"; do
  if [[ -e "$target" ]]; then
    rm -rf -- "$target"
    echo "removed $target"
  fi
done
