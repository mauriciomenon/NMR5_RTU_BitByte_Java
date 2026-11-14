# Release Distribution Guide

## Visao Geral

Os distribuiveis do BitByte sao gerados por host (cada SO gera seu formato), localmente pelos atalhos da raiz ou no
GitHub Actions pelo workflow `release.yml` (que chama os mesmos atalhos), e publicados no GitHub Releases.
Nao sao commitados no repositorio. Ferramentas e versoes fixadas: ver README, secao "Ferramentas e versoes".

## Pre-requisitos

- Windows 11: nada a instalar. O atalho baixa o JDK e o NSIS fixados em `tools/versions.env` para `.tools/` e confere o SHA-256
  (x64: Temurin; arm64: Microsoft Build of OpenJDK, pois nao ha Temurin 25.0.5+8 para Windows aarch64).
- Debian 13: `sudo apt install git curl zip fakeroot binutils` (o JDK tambem vai para `.tools/`).
- macOS: nada a instalar (JDK em `.tools/`; `ditto` e `hdiutil` sao do sistema).
- Gradle Wrapper (incluido no repo, distribuicao conferida por `distributionSha256Sum` -- sem Gradle global necessario).

## Build de todos os distribuiveis (atalhos na raiz)

```powershell
# Windows 11 x64
.\build_w11_amd64.ps1
```

```bash
# Debian 13 amd64 (nativo ou WSL)
./build_debian_amd64.sh
```

Cada atalho confere host/arquitetura (codigo de saida 2 se nao bater), prepara as ferramentas fixadas (codigo 3 +
comando exato se faltar algo), limpa temporarios, compila, testa e empacota. As linhas `[bootstrap]` do log registram
caminho e versao de cada ferramenta usada.
Existem tambem `build_w11_arm64.ps1`, `build_debian_arm64.sh`, `build_macos_arm64.sh` e `build_macos_amd64.sh`
(exercitados so no CI, pelo `release.yml`).

### Saidas

| Host | Pasta | Arquivos |
|------|-------|----------|
| Windows | `dist\w11\<arch>\` | `BitByte-<versao>-w11-<arch>-runtime-minimo.exe`, `-runtime-completo.exe`, os dois `.zip`, `-installer.exe` (NSIS, runtime minimo), `BitByte-<versao>.jar` |
| Debian | `dist/debian/<arch>/` | `BitByte-<versao>-debian-<arch>.run`, `.zip`, `.deb`, `BitByte-<versao>.jar` |
| macOS | `dist/macos/<arch>/` | `BitByte-<versao>-macos-<arch>.dmg`, `.zip` (`BitByte.app`, runtime minimo, sem assinatura Developer ID nem notarizacao), `BitByte-<versao>.jar` |

- `runtime-minimo`: runtime `jlink` com `java.base`, `java.desktop`, `java.logging` (lista do `jdeps`).
- `runtime-completo`: runtime padrao do `jpackage`.
- `.exe` / `.run` de arquivo unico: launcher autoextraivel de `tools/sfx/` (ver `tools/sfx/README.md`).
- Temporarios do empacotamento: `build/native/<os>/<arch>/dist/`.

### Limpeza

Os atalhos apagam `build/` (exceto `build/release/`), `.gradle/` e `dist/<os>/<arch>/` do proprio host.
`dist/` fica fora de `build/`, entao `./gradlew clean` nao apaga os produtos de `dist/`
(mas apaga `build/release/`: copie o que precisar antes).

## Coleta para o CI (`prepareRelease`)

```bash
./gradlew prepareRelease
```

```
build/release/
+-- BitByte-latest.jar             # alias do JAR mais novo
+-- <version>/
    +-- BitByte-<version>.jar      # universal
    +-- win-<arch>/                # so se tarefas opcionais WiX/Launch4j forem pedidas
    +-- mac-<arch>/                # host macOS (packageMacDmg)
    +-- linux-<arch>/              # host Linux (packageDeb)
    +-- RELEASE-NOTES.md
    +-- SHA256SUMS.txt
```

- A coleta COPIA (nao sincroniza): o que ja estava em `build/release/<version>/` e preservado.
- No Windows, `prepareRelease` nao exige WiX nem Launch4j. Para incluir MSI/EXE do WiX ou o EXE do Launch4j:
  `./gradlew packageWinMsi packageWinExe prepareRelease` ou `./gradlew packageWinExeSlimZip prepareRelease` (com `LAUNCH4J_EXE`).

## Distribuicao via GitHub

### Automatica (GitHub Actions)

```bash
git tag -a v<version> -m "v<version>: release notes"
git push origin v<version>
```

O workflow `release.yml` roda o atalho `build_<os>_<arch>` em um runner nativo por plataforma (Windows 11 amd64/arm64,
Debian amd64/arm64 em container `debian:trixie`, macOS arm64/amd64), confere o conjunto completo, gera
`SHA256SUMS.txt` e `RELEASE-NOTES.md` e anexa tudo ao release da tag. A tag precisa ser `v` + `projVersion`.

```bash
# Ensaio: so artefatos do workflow, nenhum release e criado ou alterado
gh workflow run release.yml -f publish=false
# Refazer a publicacao de uma tag existente
gh workflow run release.yml --ref v<version> -f publish=true
```

`release-build.yml` continua como caminho so-Linux (JAR, alias, DEB em `linux-amd64/`, notas e checksums): dispara em
release publicado a mao ou com `gh workflow run release-build.yml -f tags=v<version>` (faz checkout da tag informada).
Nao dispara mais em push de tag. Usar um ou outro para a mesma tag: os dois anexam um `.deb` e um `SHA256SUMS.txt`
de mesmo nome.

### Manual (gh CLI) - produtos locais de dist/

Alternativa ao `release.yml`, com os produtos gerados localmente:

```powershell
# 1. Windows 11 x64, na raiz do clone
.\build_w11_amd64.ps1
# 2. Debian amd64 pelo WSL, em um clone dentro do WSL
wsl -d Debian -- bash -lc 'cd ~/BiByte_java && git pull && ./build_debian_amd64.sh'
# 3. Trazer os produtos do Debian para dist\debian\amd64\ do clone Windows
wsl -d Debian -- bash -lc 'mkdir -p /mnt/c/Users/<usuario>/git/BiByte_java/dist/debian/amd64 && cp ~/BiByte_java/dist/debian/amd64/* /mnt/c/Users/<usuario>/git/BiByte_java/dist/debian/amd64/'
# 4. Anexar (--clobber: o .deb local, de runtime minimo, substitui o .deb de mesmo nome anexado pelo CI)
gh release upload --clobber v<version> (Get-ChildItem dist\w11\amd64\*, dist\debian\amd64\*).FullName
```

## Rationale

Arquivos de build/release nao sao commitados porque:
- Tamanho grande (30 a 50 MB por executavel)
- Lento clone/fetch
- Gerado localmente por cada host conforme necessario

Excecoes commitadas de proposito: `runtimes/` (instaladores oficiais do Java, < 90 MB cada) e
`tools/sfx/bin/` (launcher pre-compilado, ~0,5 MB por arquitetura).
