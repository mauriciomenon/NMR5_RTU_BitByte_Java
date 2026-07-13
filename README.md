# BiByte Conversor

[![Latest Release](https://img.shields.io/github/v/release/mauriciomenon/BiByte_java?display_name=release)](https://github.com/mauriciomenon/BiByte_java/releases/latest)
![Builds](https://img.shields.io/badge/builds-local%20%2B%20on-demand-blue)

Quickstart
- Gradle: `gradle build && gradle run`
- Ant: `ant clean jar && java -jar dist/Bitbyte.jar`
- Download direto (sempre atualizado):
  - https://github.com/mauriciomenon/BiByte_java/releases/latest/download/BiByte-latest.jar
  - Nota: se o link estiver 404, aguarde o pipeline publicar o Release mais recente ou use `gradle build` e rode o JAR em `build/libs/`.

Sumário
- Introdução rápida (1 minuto)
- Histórico de versões
- Como compilar e executar
- Guia rápido: versões x builds
- Empacotamento (jpackage, Launch4j)
- JRE portátil (jlink)
- Processo de release (rastreável)
- Estrutura do repositório

BiByte é uma ferramenta desktop em Java para engenheiros de automação e controle que trabalham com sistemas SCADA (IEC-870-5). A aplicação converte valores entre os formatos "BitByte" e "PTNO" e oferece tabelas de consulta rápida (UTRs e códigos de cores de cabos).

## Histórico de Versões

- v1.0.0 (Legado, Ant/JDK 7)
  - Estado: versão original do projeto (NetBeans + Ant + Swing + Launch4j).
  - Ferramentas: Ant, JDK 7.
  - Build: `ant jar`.
  - README (v1.0.0):
    - Java 1.7; Ant; NetBeans; UI Swing; empacotamento via Launch4j; estrutura `src/`, `test/`, `dist/`, `nbproject/`.

- v1.1.0 (Refactor + Tests, Ant/JDK 7)
  - Merge do PR de melhoria de qualidade (google-jules):
    - UI (`MyJFrame.java`): nomes de campos claros (`t1/t2/t3/t4` → `bitByteInput/ptnoInput/ptnoOutput/bitByteOutput`), remoção de boilerplate do Form Editor, lambdas no `EventQueue`, tratamento de exceções simplificado.
    - Listener: `MeuListener` atualizado para aceitar campos renomeados e um `errorLabel` na UI.
    - Lógica (`Calculos.java`): redução/remoção de `JOptionPane` em favor de funções puras e constantes para regras de conversão.
    - Testes: adição de `test/operacoes/CalculosTest.java` (JUnit 4) cobrindo conversões e casos inválidos.
  - Ferramentas: Ant, JDK 7.
  - Build: `ant jar`.

- v1.8.0 (Marco de Modernização)
  - Consolidação do plano de modernização e documentação.

- v1.9.0 (Ant + Java 17)
  - Atualização de `javac.source`/`javac.target` para 17 nos projetos Ant (`nbproject/` e `Bitbyte/nbproject/`).
  - Build (Ant) sob JDK 17: `ant clean jar`.

- v1.9.1 (Gradle inicial)
  - Introdução do Gradle (Java 17), estrutura de fontes `src/` e `test/`, e JUnit 5.

- v1.9.2 (Compatibilidade local JDK)
  - Ajustes no Gradle para compilar com JDK atual sem toolchain.

- v1.9.3 (Gradle em Java 25)
  - Gradle configurado com Java 25; Ant legado foi mantido e hoje deve permanecer em Java 8.
  - Gradle configurado com toolchain Java 25 e JUnit 5 atualizado.

- v1.9.1+ (Migração Gradual para Gradle)
  - Introdução de Gradle (Java 17), ajustes de estrutura e testes (JUnit 5), documentação atualizada.

- v2.0.0 (Gradle como principal)
  - Build, testes e execução via Gradle.
  - Ant/NetBeans (legado) mantidos no repositório para compatibilidade e referência histórica.

## Como Compilar e Executar

Ant legado:
- Requisitos: JDK 8+ + Ant.
- Comando: `ant clean jar`.
- Saída: `dist/Bitbyte.jar`.

Após migração para Gradle (1.9.1+ até 2.0.0):
- Requisitos: JDK 25 e Gradle.
- Compilar: `gradle build` (JAR em `build/libs/`).
- Executar: `gradle run` ou `java -jar build/libs/BiByte-<versao>.jar`.
- Testes: `gradle test`.

## Plano de Modernização (XP)

1. Unificação de estrutura e documentação (v1.8.0).
2. Atualizar Ant para Java 17 e validar build (v1.9.0).
3. Introduzir Gradle (Java 17), JUnit 5 e testes (v1.9.1+).
4. Migrar fluxo principal para Gradle mantendo Ant como caminho legado compativel (v2.0.0+).

## Remotes e Sync

- `origin`: GitLab (`git@gitlab.com:mauricio.menon/bitbyte_java.git`), usado para sync normal do repositorio.
- `gh`: GitHub (`https://github.com/mauriciomenon/BiByte_java.git`), usado para GitHub Releases e GitHub Actions quando GitHub estiver acessivel.
- `bitbucket`: espelho Bitbucket.
- `git rev-list --left-right --count origin/main...HEAD` retornando `0 0` significa que a branch local esta sincronizada com `origin` (GitLab).
- Erro `HTTP 403` vindo do GitHub, `gh` CLI ou remote `gh` e problema de permissao/conta GitHub. Nao reportar isso como falha de sync do `origin`.

## Releases e Artefatos

- Este repositório usa GitHub Actions para anexar JARs compilados automaticamente aos Releases.
- Como funciona:
  - Ao publicar um Release (menu Releases do GitHub) para um tag específico, a ação compila e anexa o JAR.
  - Tags suportados:
    - v1.0.x e v1.1.x: build via Ant em Java 8 (gera `dist/Bitbyte.jar`).
    - v1.8.x e v1.9.0: build via Ant em Java 17 (gera `dist/Bitbyte.jar`).
    - v1.9.1+, v2.x e v7.0.0: build via Gradle em Java 25 (gera `build/libs/*.jar`).
- Para Releases anteriores (ex.: v1.0.0 e v1.1.0):
  1. Crie um Release para cada tag (v1.0.0, v1.1.0) pelo GitHub.
  2. A action irá compilar e anexar o JAR automaticamente.

### Downloads (após Release)

| Artefato                | Link                                                     | Como gerar local |
|-------------------------|----------------------------------------------------------|------------------|
| JAR mais recente        | /releases/latest/download/BiByte-latest.jar              | `gradle build` → `build/libs/` |
| Windows EXE (slim)      | publicado no Release (se anexado)                       | `gradle packageWinSlimAll` → `build/native/win/slim/*.exe` |
| Windows MSI (auto‑cont.)| publicado no Release (se anexado)                       | `gradle packageWinMsi` → `build/native/win/msi/*.msi` |
| macOS DMG (auto‑cont.)  | publicado no Release (se anexado)                       | `gradle packageMacDmg` → `build/native/mac/*.dmg` |
| Debian DEB (auto‑cont.) | publicado no Release (se anexado)                       | `gradle packageDeb` → `build/native/deb/*.deb` |

## Resumo das Tags

| Tag(s)                         | Ferramenta | Java | Comando principal                 | Artefatos |
|--------------------------------|------------|------|-----------------------------------|-----------|
| v1.0.0, v1.1.0                 | Ant        | 7/8  | `ant jar`                         | `dist/Bitbyte.jar` |
| v1.8.0, v1.9.0                 | Ant        | 17   | `ant clean jar`                   | `dist/Bitbyte.jar` |
| v1.9.1, v1.9.2, v1.9.3         | Gradle     | 25   | `gradle build`                    | `build/libs/*.jar` |
| v2.0.0, v2.0.1, v2.0.2, v2.1.0 | Gradle     | 25   | `gradle build`                    | `build/libs/*.jar` |
| v7.0.0                          | Gradle     | 25   | `gradle prepareRelease`           | `build/release/7.0.0/` |

- As tags disparam o workflow e geram releases com JAR anexado conforme a estratégia do tag.
- Notas de release: curadas (v1.0.0 e v1.1.0) e genéricas nas demais.

## CI (GitHub Actions)

- Workflow: `.github/workflows/release-build.yml`
- Dispara em:
  - `release` (published)
  - push de tags `v*`
- Estratégia por tag:
  - v1.0.x e v1.1.x → Ant + Java 8 → `dist/Bitbyte.jar`
  - v1.8.x e v1.9.0 → Ant + Java 17 → `dist/Bitbyte.jar`
  - v1.9.1+, v2.x e v7.0.0 → Gradle + Java 25 → `build/libs/*.jar`
- Para Gradle, a versao do JAR e ajustada com o tag sem prefixo `v` via `-PprojVersion=<versao>`.
- Publica/atualiza release e anexa artefatos automaticamente.

## Builds Locais

- Ant (Java 8): validado
  - `ant clean jar` → sucesso (gera `dist/Bitbyte.jar`).
- Gradle (Java 25):
  - `gradle build`, `gradle test`, `gradle run`
  - Em ambientes restritos (como contêineres sem nativo), o Gradle pode falhar por `libnative-platform`; no ambiente local/CI roda normalmente.

## Builds TL;DR

- v1.0.x e v1.1.x
  - Ferramenta: Ant (NetBeans opcional)
  - Java: 7 (historico) | compativel localmente com Java 8 usando Ant simples
  - NetBeans: NÃO é obrigatório (apenas se quiser abrir o projeto nele)
  - Comando (direto): `ant jar` → `dist/Bitbyte.jar`
  - Observação: arquivos `nbproject/` existem para compatibilidade; build direto via Ant é preferível.

- v1.8.x e v1.9.0
  - Ferramenta: Ant (NetBeans opcional)
  - Java: 17 (no historico), Ant atual mantido compativel com Java 8
  - NetBeans: NÃO é obrigatório
  - Comando (direto): `ant clean jar` → `dist/Bitbyte.jar`

- v1.9.1, v1.9.2, v1.9.3
  - Ferramenta: Gradle (principal) | Ant ainda disponível
  - Java: 25
  - NetBeans: NÃO é obrigatório
  - Comandos (direto):
    - Gradle: `gradle build` | `gradle run` | `gradle test`
    - Ant: `ant clean jar`

- v2.0.x (principal atual)
  - Ferramenta: Gradle (recomendado) | Ant legado mantido
  - Java: 25
  - NetBeans: NÃO é obrigatório (encorajado build direto via Gradle/Ant)
  - Comandos (direto):
    - Gradle: `gradle build` | `gradle run` | `gradle test`
    - Ant: `ant clean jar`

- v7.0.0 (release major atual)
  - Ferramenta: Gradle (recomendado) | Ant legado mantido
  - Java: 25
  - NetBeans: NAO e obrigatorio
  - Comandos (direto):
    - Gradle: `gradle build` | `gradle prepareRelease`
    - Ant: `ant clean jar`

Notas importantes:
- NetBeans é opcional e mantido por compatibilidade/histórico; a forma direta (linha de comando) é recomendada.
- O mesmo JAR roda em macOS/Linux/Windows com uma JVM compatível.
- Empacotamento nativo via `jpackage` está documentado na seção “Guia Completo de Uso e Build Local”.

## Guia Completo de Uso e Build Local (macOS, Debian/Ubuntu, Windows)

- Pré‑requisitos gerais
  - JDK 25 (Temurin, Zulu ou Oracle). Verifique com: `java -version`.
  - Gradle 8/9 (opcional; você pode usar apenas o JDK + `javac/jar`).

- macOS (arm64 Apple Silicon e x64 Intel)
  - Instalar JDK: `brew install --cask temurin` (ou Temurin 25 específico se necessário)
  - Instalar Gradle: `brew install gradle`
  - Compilar: `gradle clean build`
  - Executar: `gradle run` ou `java -jar build/libs/BiByte-<versao>.jar`
  - Empacotar (opcional, nativo) via Gradle:
    - `gradle packageMacDmg` -> `build/native/mac/BiByte-<versao>-macos-<arch>.dmg`
    - Script direto: `APP_NAME=BiByte VERSION=<versao> JAR_DIR=build/libs MAIN_CLASS=bitbyte.MyJFrame MAIN_JAR=BiByte-<versao>.jar DEST=build/native/mac ICON=process-icon1.icns bash scripts/jpackage-mac.sh`
  - Observação: o JAR é multiplataforma e roda tanto em arm64 quanto em x64 desde que haja JVM compatível instalada.

- Debian/Ubuntu (amd64 e arm64)
  - Instalar JDK: `sudo apt-get update && sudo apt-get install -y temurin-25-jdk` (ou openjdk-25-jdk quando disponível)
  - Instalar Gradle (opcional): `sudo apt-get install -y gradle` (ou via SDKMAN)
  - Compilar: `gradle clean build`
  - Executar: `gradle run` ou `java -jar build/libs/BiByte-<versao>.jar`
  - Empacotar (opcional) via Gradle:
    - `.deb`: `gradle packageDeb` -> `build/native/deb/BiByte-<versao>-debian-<arch>.deb`
    - Script direto: `APP_NAME=BiByte VERSION=<versao> JAR_DIR=build/libs MAIN_CLASS=bitbyte.MyJFrame MAIN_JAR=BiByte-<versao>.jar DEST=build/native/deb ICON=process-icon1.png PACKAGE_NAME=bibyte bash scripts/jpackage-deb.sh`
    - `.rpm`: `jpackage --type rpm ...` (em distros RPM)
  - Observação: use um JDK da mesma arquitetura (amd64 ou arm64) do sistema ao empacotar.

- Windows (amd64 e arm64)
  - Instalar JDK: via winget/Chocolatey ou installer Temurin para Windows
  - Instalar Gradle (opcional): `choco install gradle` ou usar apenas o JDK
  - Compilar: `gradle clean build`
  - Executar: `gradle run` ou `java -jar build\libs\BiByte-<versao>.jar`
  - Empacotar (opcional):
    - Gradle (um comando):
      - `gradle packageWinExe` (gera EXE auto-contido em `build\native\win\exe`) - maior (inclui runtime)
      - `gradle packageWinMsi` (gera MSI auto-contido em `build\native\win\msi`) - maior (inclui runtime)
      - `gradle packageWinSlimAll` (build + jlink + Launch4j EXE "slim" em `build\native\win\slim`) - pequeno + JRE portatil ao lado
    - Scripts (PowerShell):
      - EXE: setar `APP_NAME`, `VERSION`, `MAIN_CLASS`, `JAR_DIR`, `MAIN_JAR`, `ICON`, `DEST` e rodar `./scripts/jpackage-win-exe.ps1`
      - MSI: setar `APP_NAME`, `VERSION`, `MAIN_CLASS`, `JAR_DIR`, `MAIN_JAR`, `ICON`, `DEST` e rodar `./scripts/jpackage-win.ps1`
    - Alternativa enxuta (depende de Java instalado):
      - Launch4j: setar `APP_NAME`, `VERSION`, `JAR_DIR`, `MAIN_JAR`, `ICON`, `DEST`, `LAUNCH4J_EXE` e rodar `./scripts/launch4j-win.ps1`
    - Observação: jpackage cria instaladores auto-contidos (sem depender de Java instalado), porém com tamanho maior.

## JRE Portátil com jlink (Zerar dependência de Java instalado)

- Por que: gerar um runtime Java mínimo embutido junto do executável, eliminando a necessidade de JRE no sistema.
- Módulos típicos para Swing: `java.base, java.datatransfer, java.desktop, java.logging, java.xml, java.prefs, java.naming, jdk.unsupported`.
- Windows (PowerShell):
  - `JAVA_HOME="C:\\Program Files\\Eclipse Adoptium\\jdk-25"; ./scripts/jlink-win.ps1`
  - Saída: `build\native\win\slim\jre` (use com Launch4j ou jpackage)
- macOS/Linux (bash):
  - `JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-25.jdk/Contents/Home bash scripts/jlink-unix.sh`
  - Saída: `build/native/<os>/jre`
- Com Launch4j:
  - O `.exe` procura `jre/` ao lado (já configurado). Ex.: `build\native\win\slim\BiByte-<versao>.exe` e `build\native\win\slim\jre\...`
- Com jpackage:
  - jpackage já embute um runtime próprio; use jlink apenas se quiser controlar módulos e tamanho manualmente.

## Guia Rápido: Versões x Builds (sem confusão)

- v1.0.x e v1.1.x
  - Ferramenta: Ant (NetBeans opcional)
  - Java: 7 (historico) | Ant atual mantido compativel com Java 8
  - NetBeans: opcional; build em linha de comando é preferível
  - Comando: `ant jar` → `dist/Bitbyte.jar`

- v1.8.x e v1.9.0
  - Ferramenta: Ant (NetBeans opcional)
  - Java: 17 (historico) | Ant atual mantido compativel com Java 8
  - Comando: `ant clean jar` → `dist/Bitbyte.jar`

- v1.9.1, v1.9.2, v1.9.3
  - Ferramenta: Gradle (principal) | Ant disponível
  - Java: 25
  - Comandos:
    - Gradle: `gradle build`, `gradle run`, `gradle test`
    - Ant: `ant clean jar`

- v2.0.x (principal atual)
  - Ferramenta: Gradle (recomendado) | Ant legado mantido
  - Java: 25
  - Comandos:
    - Gradle: `gradle build`, `gradle run`, `gradle test`
    - Ant: `ant clean jar`

Notas:
- NetBeans é opcional; priorize comandos diretos.
- O JAR roda em macOS/Linux/Windows com uma JVM compatível.
- Empacotamento nativo via jpackage e EXE pequeno via Launch4j documentados acima.

## Processo de Release (Rastreável)

- Preparar versão:
  - Atualize docs/README conforme necessário.
  - Opcional: defina a versão no build do release via tag (o workflow envia `-PprojVersion=<tag>`).
- Criar tag anotada:
  - `git tag -a v7.0.0 -m "v7.0.0: release major"`
  - `git push origin refs/tags/v7.0.0` para sync GitLab.
  - `git push gh refs/tags/v7.0.0` para GitHub Actions/Releases quando GitHub estiver acessivel.
- Publicação automática (GitHub Actions):
  - Para tags v1.0.x/v1.1.x → Ant/Java 8 (dist/Bitbyte.jar)
  - v1.8.x/v1.9.0 → Ant/Java 17 (dist/Bitbyte.jar)
  - v1.9.1+, v2.x e v7.0.0 → Gradle/Java 25 (build/libs/*.jar)
  - Assets anexados: JAR da versão + `BiByte-latest.jar`
- Verificar release:
  - Acompanhe a aba Actions/Release; o link de download do README sempre aponta ao mais recente.

## Rastreabilidade e Estrutura

- Build principal: `build.gradle`, `settings.gradle`, `gradle.properties`.
- Build legado: `build.xml`, `nbproject/` (compatibilidade NetBeans preservada).
- `Bitbyte/` e um snapshot legado fora do build ativo. Nao usar como fonte para menus, GUI, scripts ou empacotamento atual.
- Scripts:
  - jpackage: `scripts/jpackage-*.sh|ps1`
  - launch4j: `scripts/launch4j-win.ps1`
  - jlink: `scripts/jlink-*.sh|ps1`
- Código-fonte: `src/` (app), `test/` (JUnit 5).
- Ícones e XMLs: `process-icon1.ico`, `Bitbyte/bitbyte_Launch4j.xml`, `2.xml` e correlatos.

### Observações sobre Arquitetura (arm64 vs amd64)
- O JAR (bytecode Java) é multiplataforma. O mesmo artefato roda em qualquer SO/arquitetura com JVM compatível.
- Para empacotamento nativo (`jpackage`), use um JDK da mesma arquitetura do sistema alvo (ex.: empacotar `msi` arm64 no Windows arm64).
- Cross‑empacotamento completo não é suportado pelo `jpackage` (ex.: gerar `.msi` no Linux). Se necessário, utilize VMs/containers da plataforma alvo (QEMU/UTM/VMware) e execute os comandos locais lá.

### Build 100% Offline
- Primeiro build pode baixar dependências (JUnit). Após cache local, use `gradle --offline build`.
- Alternativa sem Gradle (apenas JDK):
  - Compilar: `javac -d out $(find src -name "*.java")`
  - Empacotar JAR com Manifest (Main-Class setada em Gradle; para manual, crie `MANIFEST.MF` com `Main-Class: bitbyte.MyJFrame`):
    - `jar cfm BiByte-manual.jar MANIFEST.MF -C out .`

## Detalhes Retroativos (v1.0.0 e v1.1.0)

- v1.0.0 (Ant/JDK7)
  - Build: `ant jar` → `dist/Bitbyte.jar`
  - Empacotamento Windows: Launch4j (`bitbyte_Launch4j.xml`).
  - Estrutura: `src/`, `test/`, `dist/`, `nbproject/`.

- v1.1.0 (Refactor + Tests, Ant/JDK7)
  - Mudanças funcionais: refinos na UI, lógica de conversão mais pura, primeiros testes unitários.
  - Build: `ant jar`.
  - Execução: `java -jar dist/Bitbyte.jar`.
