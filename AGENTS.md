# NMR5 RTU BitByte (Java) Project Instructions

## Identity
- Display name: NMR5 RTU BitByte (Java) (window title, About, Start menu, installer, .desktop)
- Slug: nmr5-rtu-bitbyte-java (jar, exe, asset prefix, .deb Package, Linux command, cache id prefix)
- Both live in src/nmr5/App.java and distribution.gradle (appName, appDisplayName); a test compares them
- "BitByte" alone is the SCADA address format the app converts (NOT BiByte -- historical typo, corrected)
- Old names kept on purpose only for upgrades: .deb Conflicts/Replaces/Provides bibyte, bitbyte; installer removes
  the old uninstall key BitByte
- Java packages: nmr5 (logic, no Swing, the modules of the Rust app) and nmr5.ui (Swing screen; Look.java draws the Rust look on Metal, no runtime dependency: the package stays GPL v2)
- Main class: nmr5.ui.Main
- The 7.x screen (src/bitbyte, operacoes, rtu_location, utils and their tests) stays out of the build
  (build.gradle exclude) until the owner approves its removal
- Repo slug: mauriciomenon/NMR5_RTU_BitByte_Java (renamed 2026-11-14 from BiByte_java; the local folder may keep the old name)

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
- Java sources: ASCII with \u escapes for accents and arrows (screen texts are the Rust ones, with accents)
- Exceptions: gradlew license text (never modify); docs/banco_scada/ NMR5 database extracts keep the original
  Unicode (UTF-8, e.g. degree sign and m3 superscript in units), owner decision 2026-11-13; resources/data/*.csv and
  resources/guia/web/ (copies of the Rust files, UTF-8 with accents), owner decision 2026-11-26
- XML files with Latin-1 encoding in legado_java8/: do NOT touch

## Repo Rules
- Shortcut products land in dist/<os>/<arch>/; Gradle prepareRelease products in build/release/<version>/; both are UPLOADED to the GitHub release
- Shortcut removes build/ except build/release/ and .gradle/ before AND after the build (tree ends with only dist/ and
  .tools/); dist/<os>/<arch>/ is replaced only after a successful build
- Clean applies ONLY to temp files (classes, tmp, test-results), NEVER to products
- ALWAYS verify products are at destination BEFORE any clean
- NEVER remove files without explicit user approval
- NEVER invent rules -- follow only what user stated
- Never commit build/ output
- Only README.md, CHANGELOG.md, RELEASE-DISTRIBUTION.md and RELEASE-NOTES-*.md as official MDs
- CHANGELOG.md: one section per version, newest first, "## Nao lancado" on top

## Windows Build
- From WSL, call Windows tools via cmd.exe
- Single-file EXE: tools/sfx launcher + jpackage app-image zip (runtime minimo ~36MB, completo ~50MB), no Java needed
- Launch4j (legacy, optional): wraps JAR, ~345KB, needs JDK 25+ installed
- WiX not installed -- do NOT attempt packageWinExe/packageWinMsi

## Key Files
- build.gradle: main build
- distribution.gradle: native packaging
- distribution-utils.gradle: version comparison, SHA256, file copy helpers
- release-notes.gradle: release notes template loader
- settings.gradle: rootProject.name = nmr5-rtu-bitbyte-java (names the jar)
- gradle.properties: version, mainClassFqn, JVM args, WSLg cursor fix
- src/nmr5/App.java: display name, slug, repo URLs, version (jar manifest), build label of Sobre, error log
- scripts/variants/bitbyte.sh: Linux/macOS/WSLg launcher of the built jar (dev only)
- scripts/variants/bitbyte.ps1: Windows PowerShell launcher of the built jar (dev only)

## Do NOT Touch
- legado_java8/: the Java 8 app (Bitbyte/ snapshot, build.xml Ant, nbproject/ NetBeans, release/compilacao/*.jar
  JDK 8 builds, Launch4j XMLs; one file name has a cedilla), moved there byte for byte, inactive
- gradlew (Gradle Wrapper binary -- original license)

## CI
- Owner rule (2026-11-14): builds and packages are generated LOCALLY with the root shortcuts; GitHub Actions only
  runs light checks (quick Linux build + tests). No packaging job, no Windows/macOS/arm job, nothing automatic on
  tags or releases
- ci.yml: Linux build + tests on push/PR (no packaging)
- publish-release.yml, release-build.yml: manual workflow dispatch only (Linux JAR + DEB for one tag; legacy Ant path
  for tags <= v1.9.0, Gradle wrapper for v1.9.1+); never triggered by tags or published releases
- Release: run build_<os>_<arch> on each host, then gh release create / gh release upload by hand

## User Preferences
- Portuguese (Brazilian) for communication
- No installation on Windows -- portable tools only
- Zero registry changes, zero PATH changes, zero environment variables
- Propose changes before executing
- Ask before removing any file
