# BitByte Conversor

[![Latest Release](https://img.shields.io/github/v/release/mauriciomenon/BiByte_java?display_name=release)](https://github.com/mauriciomenon/BiByte_java/releases/latest)
![Builds](https://img.shields.io/badge/builds-local%20%2B%20on-demand-blue)

BitByte e uma ferramenta desktop em Java para engenheiros de automacao e controle que trabalham com sistemas SCADA (IEC-870-5). Converte valores entre os formatos "BitByte" e "PTNO" e oferece tabelas de consulta rapida (UTRs e codigos de cores de cabos).

---

Versao atual: 7.0.5 (fonte unica: `gradle.properties`, chave `projVersion`; um teste falha se o README divergir).

## Downloads prontos

Baixar em https://github.com/mauriciomenon/BiByte_java/releases/latest. Nenhum dos executaveis abaixo precisa de Java instalado.

| Sistema | Arquivo | Como usar | Runtime necessario |
|---------|---------|-----------|--------------------|
| Windows 11 x64 | `BitByte-<versao>-w11-amd64-runtime-minimo.exe` (~33 MB) | Duplo clique. Arquivo unico, sem instalar | Nenhum (Java minimo embutido) |
| Windows 11 x64 | `BitByte-<versao>-w11-amd64-runtime-completo.exe` (~46 MB) | Duplo clique. Use se o "minimo" falhar | Nenhum (Java completo embutido) |
| Windows 11 x64 | `BitByte-<versao>-w11-amd64-runtime-minimo.zip` / `-runtime-completo.zip` | Extrair e abrir `BitByte\BitByte.exe` | Nenhum |
| Windows 11 x64 | `BitByte-<versao>-w11-amd64-installer.exe` (~30 MB) | Instalador (pede administrador): `Arquivos de Programas\BitByte`, atalho no menu Iniciar, desinstalador | Nenhum (Java minimo embutido) |
| Windows 11 arm64 | Os mesmos cinco arquivos com `-w11-arm64-` | Idem | Nenhum |
| Debian 13 arm64 | Os mesmos tres arquivos com `-debian-arm64` | Idem as linhas Debian abaixo | Nenhum |
| macOS arm64 (Apple Silicon) / amd64 (Intel) | `BitByte-<versao>-macos-<arch>.dmg` ou `.zip` | Abrir o `.dmg` e arrastar `BitByte.app` para Aplicativos (ou extrair o `.zip`). Sem assinatura Developer ID nem notarizacao: na primeira vez, botao direito > Abrir, ou `xattr -dr com.apple.quarantine BitByte.app` | Nenhum (Java minimo embutido) |
| Debian 13 amd64 | `BitByte-<versao>-debian-amd64.run` (~35 MB) | `chmod +x` e executar. Arquivo unico | Nenhum (Java minimo embutido) |
| Debian 13 amd64 | `BitByte-<versao>-debian-amd64.deb` (~32 MB) | `sudo apt install ./BitByte-<versao>-debian-amd64.deb`, abrir pelo menu ou `/opt/bitbyte/bin/BitByte` | Nenhum (dependencias via apt) |
| Debian 13 amd64 | `BitByte-<versao>-debian-amd64.zip` (~35 MB) | Extrair e executar `BitByte/bin/BitByte` | Nenhum |
| Qualquer SO | `BitByte-<versao>.jar` (~26 KB) | Variante "thin": `java -jar BitByte-<versao>.jar` | Java 25+ (ver [Runtimes](#runtimes)) |

Notas:
- Variante NORMAL = `runtime-minimo` (`.exe` no Windows, `.run` no Debian): leva o Java junto, e so executar.
  Variante THIN = o JAR: precisa de um Java 25+ instalado no sistema. O `.deb` e a variante do gerenciador de pacotes
  (tambem leva o Java; o apt resolve as bibliotecas de sistema).
- O `.exe` e o `.run` de arquivo unico extraem o app uma unica vez para um cache do usuario
  (`%LOCALAPPDATA%\NMR5_RTU_cache` no Windows, `~/.cache/nmr5_rtu` no Linux) e abrem direto nas proximas vezes.
  Formato descrito em `tools/sfx/README.md`.
- "runtime minimo" = Java reduzido com `jlink` aos modulos que o app usa (`java.base`, `java.desktop`, `java.logging`).
  "runtime completo" = runtime padrao do `jpackage` (todos os modulos).
- Download direto do JAR mais recente: https://github.com/mauriciomenon/BiByte_java/releases/latest/download/BitByte-latest.jar

## Ferramentas e versoes

Fonte unica das versoes, URLs de download e SHA-256 das ferramentas do build: `tools/versions.env`
(lido por `scripts/bootstrap-tools.sh` e `scripts/bootstrap-tools.ps1`; um teste falha se este README ou o
Gradle Wrapper divergirem do manifesto).

| Ferramenta | Versao | Para que serve | Onde esta fixada | Como atualizar |
|------------|--------|----------------|------------------|----------------|
| Windows | 11 (x64 validado localmente; arm64 so no CI) | Host do build Windows | `build_w11_amd64.ps1`, `build_w11_arm64.ps1` | -- |
| Debian | 13 "trixie" (amd64 validado localmente; arm64 so no CI) | Host do build Debian | `build_debian_amd64.sh`, `build_debian_arm64.sh` | -- |
| macOS | arm64 e amd64 (so no CI) | Host do build macOS | `build_macos_arm64.sh`, `build_macos_amd64.sh` | -- |
| WSL | Distro `Debian` (13.x) | Build Debian a partir do Windows | -- (ver "Build rapido") | `wsl --update`; `sudo apt upgrade` |
| JDK | Eclipse Temurin 25.0.5+8 | Compilar, testar, `jlink`, `jpackage` (Windows x64, Debian amd64/arm64, macOS arm64/amd64) | `tools/versions.env` (`JDK_*`: versao, URL da API Adoptium, SHA-256); baixado pelo atalho para `.tools/jdk-<versao>/`; toolchain em `build.gradle:12` | Trocar `JDK_VERSION`, URLs e SHA-256 no manifesto (checksums: `https://api.adoptium.net/v3/assets/release_name/eclipse/jdk-<versao>?image_type=jdk`), esta linha e `runtimes/` |
| JDK (Windows arm64) | Microsoft Build of OpenJDK 25.0.5.0.2+1 | O mesmo, no Windows arm64 (a Adoptium nao publica Temurin 25.0.5+8 para Windows aarch64) | `tools/versions.env` (`JDK_WINDOWS_ARM64_VERSION`, `_URL`, `_SHA256`) | Trocar as tres chaves (SHA-256 em `<URL>.sha256sum.txt`); remover `_VERSION` e apontar para a Adoptium quando houver Temurin |
| NSIS | 3.12 (zip portatil, x86) | Instalador `-installer.exe` do Windows | `tools/versions.env` (`NSIS_*`); baixado pelo atalho para `.tools/nsis-<versao>/`; script em `tools/nsis/installer.nsi` | Trocar `NSIS_VERSION`, `NSIS_URL` e `NSIS_SHA256` (calcular do zip do SourceForge) |
| jlink / jpackage | Os do JDK acima | Runtime minimo / app-image e `.deb` | `scripts/jlink-win.ps1:45`, `scripts/jlink-unix.sh:42` (modulos) | Rodar `jdeps --print-module-deps build/libs/BitByte-<versao>.jar` e ajustar a lista |
| Gradle Wrapper | 9.9.1 | Build (nunca Gradle global) | `tools/versions.env` (`GRADLE_*`) e `gradle/wrapper/gradle-wrapper.properties` (`distributionUrl`, `distributionSha256Sum`) | `./gradlew wrapper --gradle-version <nova> --gradle-distribution-sha256-sum <sha de services.gradle.org/distributions/gradle-<nova>-bin.zip.sha256>` e repetir no manifesto |
| JUnit | 6.1.3 (BOM) | Testes | `build.gradle:22` | Trocar a versao do `junit-bom` |
| zip, fakeroot, dpkg-deb, binutils | 3.0 / 1.37 / 1.22 / 2.44 (Debian 13) | `.zip` e `.deb` no Debian; `objcopy` para o `jlink --strip-debug` | Pacotes apt (o atalho confere e imprime a linha `sudo apt install`) | `sudo apt upgrade` |
| curl (ou wget) | Do sistema | Baixar o JDK no Debian (no Windows: `Invoke-WebRequest`) | -- | -- |
| Visual Studio / MSVC | VS 2026 (18) Community, toolset 14.5x, x64 + ARM64 | SO para recompilar o launcher `tools/sfx` (opcional) | `tools/sfx/build_launcher.ps1` (acha via vswhere) | Atualizar o VS e rodar `build_launcher.ps1` |
| Launcher SFX | Pre-compilado, `/MT` | `.exe` de arquivo unico | `tools/sfx/bin/nmr5_sfx_launcher-<arch>.exe` | `tools/sfx/build_launcher.ps1 -Arch amd64` e `-Arch arm64` |
| WiX Toolset | Nao usado por padrao | So para `packageWinExe` / `packageWinMsi` (opcionais) | -- | -- |
| Launch4j | Nao usado por padrao | So para `packageWinSlimAll` (opcional, `LAUNCH4J_EXE`) | `scripts/launch4j-win.ps1` | -- |
| Ant | Legado | Tags antigas (<= v1.9.0) | `build.xml`, `scripts/get-build-config.sh` | Nao atualizar |
| CI: imagem | `ubuntu-26.04` | GitHub Actions | `.github/workflows/*.yml` | Editar `runs-on` |
| CI: imagens do `release.yml` | `windows-2025`, `windows-11-arm`, `ubuntu-26.04`, `ubuntu-26.04-arm`, `macos-26`, `macos-15-intel` | Um runner nativo por SO/arquitetura (`jpackage` nao faz build cruzado) | `.github/workflows/release.yml` (matriz) | Editar `runner` |
| CI: container Debian | `debian:trixie@sha256:9c6e381421d0f48d1b8133e573f33c185ee16cbf505eda9c4a8a4791b25ea8a6` | Builds Debian do `release.yml` (dependencias do `.deb` resolvidas no Debian 13) | `.github/workflows/release.yml` (matriz) | Trocar o digest (indice multi-arquitetura de `debian:trixie` no Docker Hub) |
| CI: Java | Temurin 25 (ultima 25.x do `setup-java`); o `release.yml` usa o JDK do manifesto | GitHub Actions | `.github/workflows/*.yml`, `scripts/get-build-config.sh:23` | Editar `java-version` |
| CI: actions/upload-artifact | v7.0.2 `cf430e030ddbb5b0abf93d22962f4752f3646cd9` | Artefatos do `release.yml` | `.github/workflows/release.yml` | Trocar SHA + comentario da tag |
| CI: actions/download-artifact | v8.0.2 `9000827ccba6bdab643e8b6fd33ac0654aef8333` | Artefatos do `release.yml` | `.github/workflows/release.yml` | Trocar SHA + comentario da tag |
| CI: actions/checkout | v7.0.1 `3d3c42e5aac5ba805825da76410c181273ba90b1` | Checkout | `.github/workflows/*.yml` | Trocar SHA + comentario da tag |
| CI: actions/setup-java | v6.2.0 `77dd5b2ce225ea11469928ac317850245a74ae78` | JDK no CI | `.github/workflows/*.yml` | Trocar SHA + comentario da tag |
| CI: gradle/actions/setup-gradle | v6.4.1 `8da46b539cd8fe6ab27ca75128919a18d757604c` | Gradle no CI | `.github/workflows/*.yml` | Trocar SHA + comentario da tag |
| CI: softprops/action-gh-release | `b4309332981a82ec1c5618f44dd2e27cc8bfbfda` | Publicar release | `release.yml`, `release-build.yml`, `publish-release.yml` | So SHAs da allowlist do repo (Settings > Actions > General); atualizar a allowlist antes de trocar o SHA |

Nao usados neste repositorio: Qt, Python, uv, PyInstaller, Nuitka, CMake, Ninja, gcc (o app e Java puro).

## Build rapido

Um atalho por SO + arquitetura, na raiz. Cada um confere o host (sai com codigo 2 se nao bater; nao ha build cruzado),
prepara as ferramentas fixadas em `tools/versions.env` (baixa o JDK para `.tools/`, confere o SHA-256 e imprime caminho e
versao de cada ferramenta; sai com codigo 3 e imprime o comando exato se faltar algo que so o usuario pode instalar),
limpa os temporarios (`build/` exceto `build/release/`, `.gradle/` e `dist/<os>/<arch>/`), compila, roda os testes e gera
TODOS os distribuiveis em `dist/<os>/<arch>/`, listando os produtos com tamanho.

| Atalho | Host | Produz em | Produtos |
|--------|------|-----------|----------|
| `.\build_w11_amd64.ps1` | Windows 11 x64 | `dist\w11\amd64\` | 2 `.exe` de arquivo unico (runtime minimo e completo), 2 `.zip`, instalador NSIS `-installer.exe`, JAR |
| `.\build_w11_arm64.ps1` | Windows 11 arm64 (JDK: Microsoft Build of OpenJDK, ver tabela acima) | `dist\w11\arm64\` | Idem (so no CI) |
| `./build_debian_amd64.sh` | Debian 13 amd64 | `dist/debian/amd64/` | `.run`, `.zip`, `.deb` (runtime minimo), JAR |
| `./build_debian_arm64.sh` | Debian 13 arm64 | `dist/debian/arm64/` | Idem (so no CI) |
| `./build_macos_arm64.sh` | macOS arm64 | `dist/macos/arm64/` | `.dmg` e `.zip` com `BitByte.app` (runtime minimo, sem assinatura Developer ID), JAR (so no CI) |
| `./build_macos_amd64.sh` | macOS amd64 (Intel) | `dist/macos/amd64/` | Idem (so no CI) |

Requisitos a partir de um clone limpo (nenhum JDK ou Gradle instalado no sistema e usado):

- Windows: nada alem do Windows 11 e de internet no primeiro build (JDK ~135 MB e NSIS ~2 MB para `.tools/`, Gradle e JUnit para
  `%USERPROFILE%\.gradle`). Sem WiX, sem Launch4j, sem compilador. Nada e instalado nem alterado no PATH/registro.
  Se o PowerShell bloquear scripts: `powershell -ExecutionPolicy Bypass -File .\build_w11_amd64.ps1`.
- Debian: `sudo apt install git curl zip fakeroot binutils` (o atalho confere e imprime esta linha se faltar algo; o JDK vai para `.tools/`).
- macOS: nada a instalar (o JDK vai para `.tools/`; `ditto` e `hdiutil` sao do sistema). Roda no bash 3.2 do sistema.
- Apagar `.tools/` so forca um novo download; o atalho nunca apaga essa pasta.
- Debian via WSL (a partir do Windows): `wsl -d Debian -- bash -lc 'cd ~/BiByte_java && ./build_debian_amd64.sh'`
  (clonar dentro do WSL; em `/mnt/c` funciona, mas e mais lento).

Comandos Gradle do dia a dia:

| Comando | O que faz |
|--------|-----------|
| `./gradlew build` | Compilar + testar (JAR em `build/libs/`) |
| `./gradlew run` | Executar a aplicacao |
| `./gradlew test` | Rodar testes |
| `./gradlew packageWinDist` / `packageDebianDist` / `packageMacDist` | So os distribuiveis do host em `dist/<os>/<arch>/` (usado pelos atalhos) |
| `./gradlew prepareRelease` | Coletar JAR + pacote do host em `build/release/<versao>/` (usado pelo CI) |

Launchers para rodar o JAR de `build/libs/` (requerem Java 25): `./bitbyte.sh` (Linux/macOS/WSLg) e `.\bitbyte.ps1` (Windows).

Tarefas opcionais (ferramentas extras, fora dos atalhos):

| Tarefa | Requer | Saida |
|--------|--------|-------|
| `./gradlew packageWinExe` / `packageWinMsi` | WiX Toolset | `build/native/win/<arch>/exe/` ou `msi/` |
| `./gradlew packageWinSlimAll` | Launch4j (`LAUNCH4J_EXE`) | `build/native/win/<arch>/slim/` |
| `./gradlew jlinkWin` | -- | `build/native/win/<arch>/slim/jre/` (runtime minimo) |
| `./gradlew packageMacDmg` | macOS, `jpackage` no PATH | `build/native/mac/<arch>/*.dmg` (runtime completo; o atalho usa `packageMacDist`) |
| `./gradlew packageDeb` | Linux + fakeroot | `build/native/linux/<arch>/deb/*.deb` (runtime completo; usado pelo CI) |

`prepareRelease` nao depende das tarefas WiX/Launch4j; para inclui-las, pedir junto: `./gradlew packageWinMsi prepareRelease`.

## Runtimes

A pasta `runtimes/` traz os instaladores oficiais do Java (Eclipse Temurin JRE 25.0.5+8) para quem for rodar o JAR universal:

| Arquivo | Quando usar |
|---------|-------------|
| `runtimes/windows-amd64/OpenJDK25U-jre_x64_windows_hotspot_25.0.5_8.msi` | Windows x64 sem Java, para `java -jar` |
| `runtimes/linux-amd64/OpenJDK25U-jre_x64_linux_hotspot_25.0.5_8.tar.gz` | Linux x64 sem Java |
| `runtimes/linux-arm64/OpenJDK25U-jre_aarch64_linux_hotspot_25.0.5_8.tar.gz` | Linux arm64 sem Java |

- Os `.exe`, `.run`, `.zip` e `.deb` NAO precisam disso (Java embutido).
- Debian tambem pode usar o pacote do sistema: `sudo apt install openjdk-25-jre`.
- Todos os arquivos tem menos de 90 MB e estao no repositorio. Windows arm64 (nao incluido):
  https://adoptium.net/temurin/releases/?version=25&os=windows&arch=aarch64&package=jre
- Versao, URL de origem, SHA-256 e licenca: `runtimes/README.md`.

---

## Origem dos dados

| Tabela | Fonte | Verificacao |
|---|---|---|
| Cores de fios (cabos de UTR) | Documento Itaipu `6006-DC-7199-E R1`, "Tabla de correspondencia para diagramas de interconexiones - cables para TADMIC y SCADA", copia em `docs/6006-DC-7199-E_R1.pdf` | `CableTableSourceTest` fixa as linhas agrupadas do documento; em 2026-11-13 o fio do grupo II Laranja foi corrigido de 61-99 para 61-69 |
| Localizacao das UTRs | Configuracao do SCADA NMR5 (UTRs e seus canais/enlaces de comunicacao); nao ha documento publicado | Logic = `RTUNUM` e Link = `PHYADD` conferidos com a base NMR5 de 2026-07-14 nas UTRs IEC 60870-5-101; UTR506 e UTR506-1 usam IEC 60870-5-104 e mantem o Link historico, com observacao abaixo da tabela |

Ao alterar uma tabela, cite a fonte aqui e atualize o teste correspondente.

## Estrutura do Repositorio

```
BitByte_java/
|-- src/                          # 12 arquivos .java (~1.040 LOC)
|   |-- bitbyte/MyJFrame.java      # UI principal (Swing)
|   |-- operacoes/Calculos.java    # Logica de conversao
|   |-- rtu_location/              # Tabelas RTU e cores de cabos
|   `-- utils/                     # Listeners e utilitarios
|-- test/                         # Testes (JUnit)
|-- scripts/                       # Scripts de build e empacotamento (jlink, jpackage, atalhos)
|-- tools/versions.env             # Manifesto: versoes, URLs e SHA-256 das ferramentas do build
|-- tools/sfx/                     # Launcher de arquivo unico (.exe / .run), ver tools/sfx/README.md
|-- tools/nsis/installer.nsi       # Script do instalador Windows (NSIS)
|-- .tools/                        # (nao versionado) JDK e NSIS baixados pelos atalhos
|-- runtimes/                      # Instaladores oficiais do Java (Temurin JRE 25)
|-- build_<os>_<arch>.ps1 / .sh    # Atalhos de build por SO + arquitetura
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
| `BitByte-<versao>.jar` | JAR universal (multiplataforma, ~26 KB) |
| `BitByte-latest.jar` | Alias para o JAR mais recente |
| `BitByte-<versao>-w11-amd64-runtime-minimo.exe` / `-runtime-completo.exe` | Windows, arquivo unico (gerados por `build_w11_amd64.ps1`) |
| `BitByte-<versao>-w11-amd64-runtime-minimo.zip` / `-runtime-completo.zip` | Windows, pasta do app zipada |
| `BitByte-<versao>-w11-amd64-installer.exe` | Windows, instalador NSIS (runtime minimo) |
| `BitByte-<versao>-debian-amd64.run` / `.zip` / `.deb` | Debian (gerados por `build_debian_amd64.sh`) |
| `BitByte-<versao>-macos-arm64.dmg` / `.zip` | macOS, `BitByte.app` (sem assinatura Developer ID nem notarizacao) |
| `SHA256SUMS.txt` | Checksums SHA-256 de todos os arquivos acima |
| `RELEASE-NOTES.md` | Notas da versao |

Windows e Debian saem tambem em `arm64`; macOS tambem em `amd64` (Intel). O workflow `release.yml` gera e anexa
tudo sozinho, chamando em cada runner o mesmo atalho `build_<os>_<arch>` do build local.

### Processo de Release

```bash
# 1. Ensaio sem publicar: gera os artefatos do workflow (Actions > Release) para baixar e testar
gh workflow run release.yml -f publish=false

# 2. Criar tag (igual a projVersion do gradle.properties) e publicar
git tag -a v<versao> -m "v<versao>: release notes here"
git push origin v<versao>
# release.yml compila nas seis plataformas e anexa tudo ao release da tag

# Refazer a publicacao de uma tag existente:
gh workflow run release.yml --ref v<versao> -f publish=true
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

- **`release.yml`**: Dispara em tags `v*` e por disparo manual (`publish=false` por padrao: so artefatos do workflow,
  nenhum release e criado ou alterado).
  - Uma tarefa por plataforma (Windows 11 amd64/arm64, Debian amd64/arm64, macOS arm64/amd64), cada uma em runner
    nativo, chamando o atalho `build_<os>_<arch>`; as ferramentas vem de `tools/versions.env` (sem `setup-java`).
  - `checksums`: confere o conjunto completo (22 arquivos) e gera `SHA256SUMS.txt` e `RELEASE-NOTES.md`.
  - `publish`: so em push de tag, ou disparo manual em uma tag com `publish=true`. A tag precisa ser `v` +
    `projVersion`; o workflow nunca cria tags. Publica so se todas as plataformas passarem.
- **`release-build.yml`**: Caminho so-Linux (JAR + DEB). Dispara em releases publicados a mao e por disparo manual
  (`-f tags=v<versao>`); nao dispara mais em push de tag (isso e do `release.yml`).
  - Tags legadas (v1.0.x, v1.1.x): build via Ant + Java 8.
  - Tags v1.8.x/v1.9.0: build via Ant + Java 17.
  - Tags v1.9.1+, v2.x, v7.x: build via Gradle Wrapper + Java 25.
  - Disparo manual: faz checkout da tag informada (nao do branch) e publica nela.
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
| v7.0.2 | Gradle Wrapper | 25 | Wrapper, app-image, WSLg fix, nome corrigido |
| v7.0.3 | Gradle Wrapper | 25 | Executaveis de arquivo unico, runtime minimo (jlink), atalhos de build por SO/arch |
| v7.0.4 | Gradle Wrapper | 25 | Correcoes de ordenacao e mensagens, CI de release corrigido, deb com runtime minimo |
| **v7.0.5** | **Gradle Wrapper** | **25** | **Tabela de cabos corrigida (6006-DC-7199-E R1), build reproduzivel com JDK baixado e conferido** |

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
- Empacotamento nativo (`jpackage`) requer JDK completo; os atalhos usam o JDK de `.tools/` (nao depende do PATH nem de `JAVA_HOME`).

## Regras do Repositorio

- **ASCII only**: nenhum caractere acentuado, cedilha ou especial em arquivos tracked.
- **Branch lock**: sempre verificar e perguntar em que branch esta antes de trabalhar. NAO mudar de branch a menos que solicitado.
- **Artifacts de build nunca commitados**: `build/`, `dist/`, `release/` estao em `.gitignore`.
- **Produtos vs temporarios**: os atalhos de build gravam os PRODUTOS (JAR, EXE, zip, run, deb) em `dist/<os>/<arch>/` e o CI em `build/release/<version>/`; ambos devem ser SUBIDOS ao GitHub release. Clean aplica-se APENAS a temporarios (classes, tmp, test-results). NUNCA apagar produtos.
- **Pos-build obrigatorio**: apos gerar produtos, verificar que estao no destino correto ANTES de qualquer clean.
- **MDs oficiais**: apenas `README.md`, `RELEASE-DISTRIBUTION.md` e `RELEASE-NOTES-*.md` no root (mais `runtimes/README.md` e `tools/sfx/README.md`). Outros MDs so com solicitacao.
- **Config de ferramentas/IA**: pastas e arquivos comecando com `.` (exceto `.git*`, `.github/`) nao tracked.
