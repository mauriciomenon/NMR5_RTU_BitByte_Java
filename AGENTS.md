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
- JDK 25 in WSL: /usr/lib/jvm/java-25-openjdk-amd64
- JDK 25 portable Windows: C:\Users\mauri\Downloads\bibyte-portable\jdk-25.0.3+9
- Launch4j portable Windows: C:\Users\mauri\Downloads\bibyte-portable\launch4j-3.50-win32\launch4j\launch4jc.exe
- Version: read from gradle.properties (projVersion)

## Encoding
- ASCII only in ALL tracked files (no accents, cedillas, special chars)
- gradlew license text is the ONLY exception (never modify)
- XML files with Latin-1 encoding in Bitbyte/ snapshot: do NOT touch

## Repo Rules
- Products (JAR, EXE, zip, deb) must be MOVED to build/release/<version>/ and UPLOADED to GitHub release
- Clean applies ONLY to temp files (classes, tmp, test-results), NEVER to products
- ALWAYS verify products are at destination BEFORE any clean
- NEVER remove files without explicit user approval
- NEVER invent rules -- follow only what user stated
- Never commit build/ output
- Only README.md and RELEASE-NOTES-*.md as official MDs

## Windows Build
- From WSL, call Windows tools via cmd.exe
- Launch4j: generates single EXE (wraps JAR, ~345KB, needs JDK 25+)
- jpackage app-image: self-contained with JRE (~124MB, no Java needed, ~46MB zipped)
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
- release-build.yml: tag-triggered, legacy Ant path for tags <= v1.9.0, Gradle wrapper for v1.9.1+

## User Preferences
- Portuguese (Brazilian) for communication
- No installation on Windows -- portable tools only
- Zero registry changes, zero PATH changes, zero environment variables
- Propose changes before executing
- Ask before removing any file
