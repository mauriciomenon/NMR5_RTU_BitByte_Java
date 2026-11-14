# BitByte Project Instructions

## Identity
- App name: BitByte (NOT BiByte -- historical typo, corrected)
- Java package: bitbyte (lowercase)
- Main class: bitbyte.MyJFrame
- Repo slug: mauriciomenon/BiByte_java (original GitHub name, NOT renamed)

## Branch
- Default and only active branch: main
- ALWAYS verify and ask which branch before starting work
- NEVER switch branches unless explicitly requested

## Build
- Use Gradle Wrapper: ./gradlew (never global gradle)
- Tool versions, URLs and SHA-256: tools/versions.env (single source; a test checks README and the wrapper against it)
- Root shortcuts download the pinned Temurin JDK into .tools/ (gitignored, never cleaned) and ignore system JDKs
- System JDKs for ad-hoc ./gradlew runs: WSL /usr/lib/jvm/java-25-openjdk-amd64; Windows C:\Program Files\Eclipse Adoptium\jdk-25.0.5.8-hotspot
- Launch4j: optional, only for the legacy packageWinExeSlim task (not installed)
- Full distributables: root shortcuts build_<os>_<arch> (see README "Build rapido")
- Version: read from gradle.properties (projVersion)

## Encoding
- ASCII only in ALL tracked files (no accents, cedillas, special chars)
- Exceptions: gradlew license text (never modify); docs/nmr5_db4_*/ NMR5 database extracts keep the original
  Unicode (UTF-8, e.g. degree sign and m3 superscript in units), owner decision 2026-11-13
- XML files with Latin-1 encoding in Bitbyte/ snapshot: do NOT touch

## Repo Rules
- Shortcut products land in dist/<os>/<arch>/; Gradle prepareRelease products in build/release/<version>/; both are UPLOADED to the GitHub release
- Shortcut clean removes build/ except build/release/, plus .gradle/ and dist/<os>/<arch>/
- Clean applies ONLY to temp files (classes, tmp, test-results), NEVER to products
- ALWAYS verify products are at destination BEFORE any clean
- NEVER remove files without explicit user approval
- NEVER invent rules -- follow only what user stated
- Never commit build/ output
- Only README.md and RELEASE-NOTES-*.md as official MDs

## Windows Build
- From WSL, call Windows tools via cmd.exe
- Single-file EXE: tools/sfx launcher + jpackage app-image zip (runtime minimo ~33MB, completo ~46MB), no Java needed
- Launch4j (legacy, optional): wraps JAR, ~345KB, needs JDK 25+ installed
- WiX not installed -- do NOT attempt packageWinExe/packageWinMsi

## Key Files
- build.gradle: main build
- distribution.gradle: native packaging
- distribution-utils.gradle: version comparison, SHA256, file copy helpers
- release-notes.gradle: release notes template loader
- settings.gradle: rootProject.name = BitByte
- gradle.properties: version, mainClassFqn, JVM args, WSLg cursor fix
- bitbyte.sh: Linux/macOS/WSLg launcher
- bitbyte.ps1: Windows PowerShell launcher

## Do NOT Touch
- Bitbyte/ snapshot (legacy NetBeans tree, inactive, name has cedilla in filesystem)
- gradlew (Gradle Wrapper binary -- original license)
- release/compilacao/*.jar (guaranteed JDK 8 builds for legacy compat)
- nbproject/ (legacy NetBeans config)

## CI
- ci.yml: build + tests on push/PR
- publish-release.yml: manual workflow dispatch
- release.yml: v* tags and manual dispatch (publish=false = workflow artifacts only); runs the root shortcuts on one
  native runner per OS/arch (w11, debian, macos x amd64, arm64) and publishes all products + SHA256SUMS.txt
- release-build.yml: Linux-only path (release published by hand, or manual dispatch with a tag); legacy Ant path for
  tags <= v1.9.0, Gradle wrapper for v1.9.1+; no longer tag-triggered

## User Preferences
- Portuguese (Brazilian) for communication
- No installation on Windows -- portable tools only
- Zero registry changes, zero PATH changes, zero environment variables
- Propose changes before executing
- Ask before removing any file
