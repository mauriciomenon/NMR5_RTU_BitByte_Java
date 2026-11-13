#!/usr/bin/env bash
# Debian arm64: clean, build, test and create all distributables in dist/debian/arm64/ (see README, Build rapido).
set -Eeuo pipefail
exec bash "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/scripts/build-dist.sh" debian arm64
