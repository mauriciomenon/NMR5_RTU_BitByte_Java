#!/usr/bin/env bash
# macOS amd64 (Intel): clean, build, test and create the DMG + zip + jar in dist/macos/amd64/ (see README, Build rapido).
set -Eeuo pipefail
exec bash "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/scripts/build-dist.sh" macos amd64
