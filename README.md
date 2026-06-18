# BitByte Conversor

[![Latest Release](https://img.shields.io/github/v/release/mauriciomenon/BiByte_java?display_name=release)](https://github.com/mauriciomenon/BiByte_java/releases/latest)
![Builds](https://img.shields.io/badge/builds-local%20%2B%20on-demand-blue)

BitByte e uma ferramenta desktop em Java para engenheiros de automacao e controle que trabalham com sistemas SCADA (IEC-870-5). Converte valores entre os formatos "BitByte" e "PTNO" e oferece tabelas de consulta rapida (UTRs e codigos de cores de cabos).

---

## Quick Start

```bash
# Requisito: JDK 25
./gradlew build
./gradlew run
# ou: java -jar build/libs/BitByte-7.0.2.jar
```

Download direto: https://github.com/mauriciomenon/BitByte_java/releases/latest/download/BitByte-latest.jar

---

## Como Compilar e Executar

| Comando | O que faz |
|--------|-----------|
| `./gradlew clean build` | Compilar + testar (JAR em `build/libs/`) |
| `./gradlew run` | Executar a aplicacao |
| `./gradlew test` | Rodar testes |
| `./gradlew prepareRelease` | Gerar release local completo |

Launchers (nao requerem Gradle):
- Linux/macOS/WSLg: `./bitbyte.sh`
- Windows: `.\bitbyte.ps1`

---

## Empacotamento Nativo

Gerado por host (cada SO gera seu formato):

| Plataforma | Comando | Saida |
|------------|--------|-------|
| Windows app-image | `./gradlew packageWinExe` (requer WiX) ou `jpackage --type app-image` | `build/native/win/amd64/app-image/BitByte/BitByte.exe` |
| Windows MSI | `./gradlew packageWinMsi` (requer WiX) | `build/native/win/amd64/msi/*.msi` |
| Windows slim EXE | `./gradlew packageWinSlimAll` (Launch4j + jlink) | `build/native/win/amd64/slim/` |
| macOS DMG | `./gradlew packageMacDmg` | `build/native/mac/<arch>/*.dmg` |
| Debian DEB | `./gradlew packageDeb` | `build/native/linux/<arch>/deb/*.deb` |

> **App-image Windows** e auto-contido (inclui JRE portatil ~124MB). Nao requer Java instalado nem WiX. Para distribuir: zipar a pasta `BitByte/`.

> **EXE/MSI** requerem WiX Toolset no Windows. Sem WiX, use `--type app-image`.

### JRE Portatil com jlink

```bash
# Windows (PowerShell)
./gradlew jlinkWin
# Linux/macOS (bash)
bash scripts/jlink-unix.sh
```

---

## Estrutura do Repositorio

```
BitByte_java/
|-- src/                          # 12 arquivos .java (~1.040 LOC)
|   |-- bitbyte/MyJFrame.java      # UI principal (Swing)
|   |-- operacoes/Calculos.java    # Logica de conversao
|   |-- rtu_location/              # Tabelas RTU e cores de cabos
|   `-- utils/                     # Listeners e utilitarios
|-- test/                         # 7 arquivos .java (JUnit 5)
|-- scripts/                       # Scripts de build nativo (jpackage, jlink, Launch4j)
|-- build.gradle                   # Build principal (Gradle)
|-- distribution.gradle             # Empacotamento nativo
|-- gradlew / gradlew.bat          # Gradle Wrapper (sem Gradle global necessario)
|-- bitbyte.sh / bitbyte.ps1        # Launchers
|-- Bitbyte/                       # [!] e um snapshot legado fora do build ativo. NAO usar como fonte
|-- build.xml                      # Build legado Ant (preservado)
`-- .github/workflows/             # CI/CD
```

---

## Releases e Artefatos

Cada release no GitHub inclui:

| Artefato | Descricao |
|----------|-----------|
| `BitByte-<version>.jar` | JAR universal (multiplataforma, ~25KB) |
| `BitByte-latest.jar` | Alias para o JAR mais recente |
| `win-amd64/BitByte.exe` | App-image auto-contido Windows |
| `linux-amd64/*.deb` | Debian package |
| `mac-<arch>/*.dmg` | macOS DMG |
| `SHA256SUMS.txt` | Checksums SHA-256 |

### Processo de Release

```bash
# 1. Build local
./gradlew clean build

# 2. Gerar release
./gradlew prepareRelease

# 3. Criar tag e publicar
git tag -a v7.0.2 -m "v7.0.2: release notes here"
git push origin v7.0.2
# ? GitHub Actions compila, publica e anexa artefatos automaticamente
```

## Builds Legados (JDK 8)

A pasta `release/compilacao/` contem builds compilados com JDK 8 para
garantia de compatibilidade com instalacoes antigas de Java.

| Arquivo | Build | Uso |
---------|-------|-----|
| `BiByte-ant-compilacao-20260424-1646.jar` | Apache Ant + JDK 8 | Referencia -- rodar com `java -jar` em PCs com JDK 8 |
| `BiByte-gradle-compilacao-20260424-1646.jar` | Gradle + JDK 8 | Referencia -- rodar com `java -jar` em PCs com JDK 8 |

Estes JARs **nao sao** a versao atual. Use-os apenas se o JAR da
release mais recente falhar em instalacoes legadas.

---

## Releases CI (GitHub Actions)

- **`release-build.yml`**: Dispara em tags `v*` e releases publicados.
  - Tags legadas (v1.0.x, v1.1.x): build via Ant + Java 8.
  - Tags v1.8.x/v1.9.0: build via Ant + Java 17.
  - Tags v1.9.1+, v2.x, v7.x: build via Gradle Wrapper + Java 25.
- **`ci.yml`**: Build + testes em push/PR para `main`.
- **`publish-release.yml`**: Release manual via workflow dispatch.

---

## Historico de Versoes

| Versao | Build | Java | Nota |
|--------|-------|------|------|
| v1.0.0 | Ant | 7 | Versao original (NetBeans + Ant + Swing + Launch4j) |
| v1.1.0 | Ant | 7/8 | Refactor + primeiros testes unitarios |
| v1.8.0 | -- | -- | Marco de modernizacao e documentacao |
| v1.9.0 | Ant | 17 | Atualizacao do Ant para Java 17 |
| v1.9.1-v1.9.3 | Gradle | 25 | Introducao do Gradle, JUnit 5 |
| v2.0.0 | Gradle | 25 | Gradle como build principal; Ant legado mantido |
| v2.1.0 | Gradle | 25 | Empacotamento jpackage + Launch4j + jlink |
| v7.0.0 | Gradle | 25 | Release major, coleta de artefatos por OS/arch |
| **v7.0.2** | **Gradle Wrapper** | **25** | **Wrapper, app-image, WSLg fix, nome corrigido** |

---

## Build 100% Offline

Apos o primeiro build (que baixa dependencias JUnit):
```bash
./gradlew build --offline
```

---

## Observacoes

- O JAR e multiplataforma -- roda em qualquer SO/arquitetura com JVM 25+.
- `Bitbyte/` e um snapshot legado fora do build ativo. NAO usar como fonte.
- NetBeans (`nbproject/`) e opcional e mantido apenas para compatibilidade historica.
- Empacotamento nativo (`jpackage`) requer JDK completo (com `jpackage` no PATH).

## Regras do Repositorio

- **ASCII only**: nenhum caractere acentuado, cedilha ou especial em arquivos tracked.
- **Branch lock**: sempre verificar e perguntar em que branch esta antes de trabalhar. NAO mudar de branch a menos que solicitado.
- **Artifacts de build nunca commitados**: `build/`, `dist/`, `release/` estao em `.gitignore`.
- **Produtos vs temporarios**: apos build, PRODUTOS gerados (JAR, EXE, zip, deb) devem ser MOVIDOS para destino adequado (`build/release/<version>/`) e SUBIDOS ao GitHub release. Clean aplica-se APENAS a temporarios (classes, tmp, test-results). NUNCA apagar produtos.
- **Pos-build obrigatorio**: apos gerar produtos, verificar que estao no destino correto ANTES de qualquer clean.
- **MDs oficiais**: apenas `README.md` e `RELEASE-NOTES-*.md` no root. Outros MDs so com solicitacao.
- **Config de ferramentas/IA**: pastas e arquivos comecando com `.` (exceto `.git*`, `.github/`) nao tracked.
