# Release Distribution Guide

## Visao Geral

Release artifacts para BitByte sao gerados localmente por host (cada SO gera seu formato) e publicados no GitHub Releases. Nao sao commitados no repositorio.

## Pre-requisitos

- JDK 25 (Temurin, Zulu ou Oracle)
- Gradle Wrapper (incluido no repo -- sem Gradle global necessario)

## Build de Artefatos

```bash
# Build + testes
./gradlew clean build

# Gerar release local (JAR + pacote do host)
./gradlew prepareRelease
```

### Empacotamento por Plataforma

```bash
# Windows (requer WiX para EXE/MSI)
./gradlew packageWinExe           # build/native/win/amd64/exe/
./gradlew packageWinMsi           # build/native/win/amd64/msi/
./gradlew packageWinSlimAll       # build/native/win/amd64/slim/ (Launch4j + JRE portatil)

# App-image Windows (sem WiX, auto-contido)
jpackage --type app-image --name BitByte --app-version 7.0.2 \
  --input build/libs --main-jar BitByte-7.0.2.jar --main-class bitbyte.MyJFrame \
  --icon process-icon1.ico --dest build/native/win/amd64/app-image/

# macOS
./gradlew packageMacDmg           # build/native/mac/<arch>/

# Linux
./gradlew packageDeb              # build/native/linux/<arch>/deb/
```

### Saidas

| Artefato | Caminho |
|----------|---------|
| JAR | `build/libs/BitByte-<version>.jar` |
| Latest JAR | `build/release/BitByte-latest.jar` |
| Checksums | `build/release/<version>/SHA256SUMS.txt` |
| Windows | `build/native/win/<arch>/app-image/BitByte/BitByte.exe` |
| macOS | `build/native/mac/<arch>/*.dmg` |
| Linux | `build/native/linux/<arch>/deb/*.deb` |

## Estrutura de Release

```
build/release/<version>/
+-- BitByte-<version>.jar          # universal
+-- BitByte-latest.jar             # alias (symlink no CI)
+-- win-amd64/                     # quando gerado em host Windows
+-- mac-amd64/ ou mac-arm64/       # quando gerado em host macOS
+-- linux-amd64/ ou linux-arm64/   # quando gerado em host Linux
+-- RELEASE-NOTES.md
+-- SHA256SUMS.txt
```

## Distribuicao via GitHub

### Manual (gh CLI)

```bash
# Build + coleta
./gradlew clean prepareRelease

# Publicar release
gh release create v<version> build/release/BitByte-latest.jar build/release/<version>/* \
  --title "BitByte <version>" \
  --notes-file build/release/<version>/RELEASE-NOTES.md
```

### Automatica (GitHub Actions)

Basta criar a tag:

```bash
git tag -a v<version> -m "v<version>: release notes"
git push origin v<version>
```

O workflow `release-build.yml` compila, coleta e publica automaticamente.

## Rationale

Arquivos de build/release nao sao commitados porque:
- Tamanho grande (app-image Windows ~124MB)
- Lento clone/fetch
- Gerado localmente por cada host conforme necessario
