#!/usr/bin/env bash
set -euo pipefail

tag="${INPUT_TAGS:-}"
tag="${tag%%,*}"
tag="${tag//[[:space:]]/}"
if [[ -z "${tag}" ]]; then tag="${RELEASE_TAG:-}"; fi
if [[ -z "${tag}" ]]; then tag="${REF_NAME:-}"; fi

if [[ ! "${tag}" =~ ^v[0-9]+\.[0-9]+\.[0-9]+([-.+][A-Za-z0-9._-]+)?$ ]]; then
  echo "Unsupported tag format: ${tag}" >&2
  exit 1
fi

version="${tag#v}"
base="${version%%[-+]*}"
IFS='.' read -r major minor patch <<< "${base}"
major_num=$((10#${major}))
minor_num=$((10#${minor}))
patch_num=$((10#${patch}))

build_system="gradle"
java_version="25"
source_artifact=""

if (( major_num == 1 && minor_num <= 1 )); then
  build_system="ant"
  java_version="8"
  source_artifact="dist/Bitbyte.jar"
elif (( major_num == 1 && (minor_num < 9 || (minor_num == 9 && patch_num == 0)) )); then
  build_system="ant"
  java_version="17"
  source_artifact="dist/Bitbyte.jar"
fi

echo "tag=${tag}"
echo "version=${version}"
echo "build_system=${build_system}"
echo "java=${java_version}"
echo "artifact=build/release/${version}"
echo "source_artifact=${source_artifact}"
