# Release Distribution Guide

## Visao Geral

Os distribuiveis do BitByte sao gerados LOCALMENTE por host (cada SO gera seu formato) pelos atalhos da raiz e
publicados a mao no GitHub Releases. O GitHub Actions nao gera pacotes: so roda build + testes rapidos no Linux.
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
(rodar no proprio host arm64 / Mac; nao ha build cruzado).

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

## Coleta opcional (`prepareRelease`)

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

Regra do repositorio: builds e pacotes sao gerados localmente. Nenhum workflow roda sozinho em tag ou release; o
`ci.yml` so compila e testa no Linux.

### Manual (gh CLI) - produtos locais de dist/

```powershell
# 1. Windows 11 x64, na raiz do clone
.\build_w11_amd64.ps1
# 2. Debian amd64 pelo WSL, num clone no disco do Linux (nunca /mnt/c: o atalho recusa); <dir> e o clone,
#    ex.: ~/src/BiByte_java (git clone https://github.com/mauriciomenon/BiByte_java.git ~/src/BiByte_java)
wsl -d Debian -- bash -lc 'cd <dir> && git pull --ff-only && ./build_debian_amd64.sh'
# 3. Trazer os produtos do Debian para dist\debian\amd64\ do clone Windows, trocando a pasta inteira
#    (sem sobra de versao antiga)
wsl -d Debian -- bash -lc 'd=/mnt/c/Users/<usuario>/git/BiByte_java/dist/debian/amd64 && rm -rf "$d" && mkdir -p "$d" && cp <dir>/dist/debian/amd64/* "$d"/'
# 4. Criar a tag (v + projVersion) e o release
git tag -a v<version> -m "v<version>: release notes"
git push origin v<version>
gh release create v<version> --title "v<version>" --notes-file RELEASE-NOTES-v<version>.md
# 5. Anexar so os produtos desta versao (--clobber substitui um arquivo de mesmo nome ja anexado)
$files = (Get-ChildItem dist\w11\amd64\BitByte-<version>*, dist\debian\amd64\BitByte-<version>*).FullName
gh release upload --clobber v<version> $files
# 6. SHA256SUMS.txt dos mesmos arquivos (nenhum script gera): nomes sem pasta, formato do sha256sum
$files | ForEach-Object { '{0}  {1}' -f (Get-FileHash -Algorithm SHA256 $_).Hash.ToLowerInvariant(), (Split-Path -Leaf $_) } |
    Set-Content -Encoding ascii SHA256SUMS.txt
gh release upload --clobber v<version> SHA256SUMS.txt
```

Outros hosts (Windows arm64, Debian arm64, macOS arm64/amd64): rodar o atalho `build_<os>_<arch>` no proprio host e
anexar com `gh release upload --clobber v<version> dist/<os>/<arch>/BitByte-<version>*` (e refazer o
`SHA256SUMS.txt` com todos os arquivos do release).

### Workflows manuais (opcionais)

`release-build.yml` e `publish-release.yml` so rodam por disparo manual (`workflow_dispatch`); nao disparam em tag
nem em release publicado. Geram no Linux JAR, alias, DEB (`linux-amd64/`), notas e checksums para uma tag e anexam
ao release. O caminho normal e o manual acima.

## Rationale

Arquivos de build/release nao sao commitados porque:
- Tamanho grande (30 a 50 MB por executavel)
- Lento clone/fetch
- Gerado localmente por cada host conforme necessario

Excecoes commitadas de proposito: `runtimes/` (instaladores oficiais do Java, < 90 MB cada) e
`tools/sfx/bin/` (launcher pre-compilado, ~0,5 MB por arquitetura).
