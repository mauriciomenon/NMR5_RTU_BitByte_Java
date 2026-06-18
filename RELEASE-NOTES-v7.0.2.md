# BitByte 7.0.2

Data: 2026-06-17

## Highlights

- Gradle Wrapper adicionado ao projeto -- basta `./gradlew build`, sem Gradle instalado.
- Estrutura de build reorganizada por OS e arquitetura (`build/native/<os>/<arch>/`).
- Release organizado por plataforma (`build/release/<version>/<os>-<arch>/`).
- App-image Windows auto-contido gerado via `jpackage --type app-image` (sem WiX).
- Cursor fix WSLg/XWayland (`XCURSOR_THEME=breeze`).
- Launchers: `bitbyte.sh` (Linux/macOS/WSLg) e `bitbyte.ps1` (Windows).
- CRLF ? LF normalizado em scripts shell (`.gitattributes` com `*.sh text eol=lf`).
- CI migrada do Gradle 9.2.0 hardcoded para Gradle Wrapper (`./gradlew`).

## Artefatos

- JAR: `BitByte-7.0.2.jar` (universal, 25KB).
- Latest alias: `BitByte-latest.jar`.
- Windows app-image: `win-amd64/BitByte/BitByte.exe` (auto-contido, ~124MB).
- Debian DEB: `linux-amd64/BitByte-7.0.2-debian-amd64.deb` (~35MB).

## Como usar

- Java instalado: `java -jar BitByte-7.0.2.jar`
- Launcher Linux/macOS: `./bitbyte.sh`
- Launcher Windows: `.\bitbyte.ps1`
- Windows auto-contido: `win-amd64\BitByte\BitByte.exe`

## Build

```bash
./gradlew clean build    # compilar + testar
./gradlew run             # executar
./gradlew test            # testes only
./gradlew prepareRelease  # gerar release local
```

## Historico de versoes anteriores

Consulte o README.md para o historico completo de v1.0.0 a v7.0.0.
