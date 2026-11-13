#!/usr/bin/env bash
# Debian amd64: clean, build, test and create all distributables in dist/debian/amd64/ (see README, Build rapido).
set -Eeuo pipefail
exec bash "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/scripts/build-dist.sh" debian amd64
