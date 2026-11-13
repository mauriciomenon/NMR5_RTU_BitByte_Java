#!/usr/bin/env bash
# Self-extracting launcher header. make_run.sh fills @ID@ and @EXE_REL@ and appends a tar.gz payload.
set -Eeuo pipefail
id='@ID@'
exe_rel='@EXE_REL@'
cache_root="${XDG_CACHE_HOME:-$HOME/.cache}/nmr5_rtu"
app="$cache_root/$id"
if [[ ! -x "$app/$exe_rel" ]]; then
  mkdir -p "$cache_root"
  tmp="$(mktemp -d "$cache_root/.$id.XXXXXX")"
  trap 'rm -rf -- "$tmp"' EXIT
  line="$(awk '/^__PAYLOAD_BELOW__$/ {print NR + 1; exit}' "$0")"
  tail -n +"$line" "$0" | tar -xz -C "$tmp"
  rm -rf -- "$app"
  mv -- "$tmp" "$app"
  trap - EXIT
fi
# shellcheck disable=SC2093 # nothing below is script: the marker line starts the binary payload
exec "$app/$exe_rel" "$@"
__PAYLOAD_BELOW__
