# Release Distribution Guide

## Overview

Release artifacts for BiByte are large (43+ MiB with embedded JRE) and are **not stored in this repository** for performance reasons.

## Building Release Artifacts

### Prerequisites
- Java 25 JDK
- Gradle 9.2.0+
- jpackage and jlink tools

### Build Steps

```bash
# Build the project
gradle clean build

# Generate distribution packages
gradle packageMacDmg                # macOS host: creates DMG in out/mac
gradle packageDeb                   # Linux host: creates DEB in out/deb
gradle packageWinExe                # Windows host: creates EXE in out/win
gradle packageWinMsi                # Windows host: creates MSI in out/win
```

### Output Locations

- **JAR files**: `build/libs/BiByte-*.jar`
- **Latest JAR alias**: `release/BiByte-latest.jar`
- **macOS**: `out/mac/BiByte-*-macos-*.dmg`
- **Windows**: `out/win/BiByte-*-windows-*.exe` and `out/win/BiByte-*-windows-*.msi`
- **Linux**: `out/deb/BiByte-*-debian-*.deb`

`prepareRelease` collects the JAR and the native package for the current host.
Run it on each target host when preparing multi-platform release assets.

## Distribution Strategy

### For GitHub Releases
1. Use GitHub's **Releases** feature to attach built artifacts
2. Do NOT commit distribution files to the repository
3. Upload artifacts via the GitHub UI or using `gh release upload`

### For Automated CI/CD
Use `.github/workflows/publish-release.yml` workflow to:
1. Build artifacts automatically on tag push
2. Create GitHub Release
3. Upload artifacts directly to release

## .gitignore Rationale

The `release/` directory and build artifacts are ignored because:
- **Large file overhead**: macOS bundle is 174 files, 43+ MiB
- **Slow clone/fetch**: Unnecessary for development
- **Git push timeouts**: HTTP 408 errors on large pushes
- **Duplication**: Built locally on each machine as needed

## Manual Release Publishing

To publish a release manually:

```bash
# 1. Build locally
gradle clean build
gradle packageMacDmg      # macOS only
gradle packageDeb         # Linux only

# 2. Create GitHub release (using gh CLI)
gh release create v2.1.0 build/libs/BiByte-2.1.0.jar \
  --title "Version 2.1.0" \
  --notes "Release notes here"

# 3. Or upload to existing release
gh release upload v2.1.0 build/libs/BiByte-2.1.0.jar
```

## Automating with GitHub Actions

The repository includes a reusable workflow that:
1. Builds all distribution packages
2. Creates/updates GitHub Release
3. Uploads artifacts automatically

Trigger by pushing a tag: `git tag v2.1.0 && git push origin v2.1.0`
