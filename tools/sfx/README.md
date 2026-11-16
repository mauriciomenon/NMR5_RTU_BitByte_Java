# tools/sfx - executavel de arquivo unico

Transforma a pasta do app (jpackage app-image) em UM arquivo que abre com duplo clique.
Mesmo formato usado nos tres repositorios NMR5 RTU (Java, Python, C++).

## Windows (.exe)

Formato do arquivo final:

```
[launcher exe][zip do app][utf8 "cacheId|exeRelPath"][u32 cfgLen][u64 zipLen]["NMR5SFX1"]
```

- `cacheId` ja inclui os 12 primeiros hex do SHA-256 do zip (`<id>-<sha12>`).
- Na primeira execucao o launcher extrai o zip com `System32\tar.exe` para
  `%LOCALAPPDATA%\NMR5_RTU_cache\<cacheId>` e inicia `exeRelPath`. Nas seguintes so inicia.
- Limpeza (depois de iniciar o app): apaga `<cache>\<prefixo>*`, onde prefixo = cacheId sem o trecho final
  `-<versao>-<sha12>`, e as pastas com os nomes antigos (`nmr5-rtu-*` menos `nmr5-rtu-bitbyte-*`, `BitByte-*`),
  exceto a pasta atual e pastas em uso. Por isso o id do Java e `<app>-<variante>-<versao>`
  (`nmr5-rtu-bitbyte-java-runtime-minimo-<versao>`): minimo e completo nao apagam o cache um do outro.
  `sfx_launcher.cpp` e identico nos tres repositorios NMR5.
- Launcher e subsistema GUI: nao abre console. Argumentos sao repassados ao app.
- Para liberar espaco ou forcar nova extracao: apagar `%LOCALAPPDATA%\NMR5_RTU_cache`.

Arquivos:

| Arquivo | Funcao |
|---------|--------|
| `sfx_launcher.cpp` | Fonte do launcher (Win32, C++20, CRT estatico /MT) |
| `bin/nmr5_sfx_launcher-amd64.exe`, `bin/nmr5_sfx_launcher-arm64.exe` | Launcher PRE-COMPILADO com o icone do app (commitado) |
| `make_single_exe.ps1` | Junta launcher + zip + rodape. So precisa de PowerShell |
| `build_launcher.ps1` | Recompila o launcher com MSVC (vswhere + vcvarsall) |

Uso:

```powershell
powershell -File tools\sfx\make_single_exe.ps1 -Launcher tools\sfx\bin\nmr5_sfx_launcher-amd64.exe `
  -Zip app.zip -CacheId nmr5-rtu-bitbyte-java-runtime-minimo-7.4.0 -ExeRel nmr5-rtu-bitbyte-java\nmr5-rtu-bitbyte-java.exe -Out app-single.exe
```

Quando recompilar o launcher (`build_launcher.ps1 -Arch amd64` e `-Arch arm64`):

- `sfx_launcher.cpp` mudou;
- o icone `process-icon1.ico` mudou;
- atualizacao de seguranca do MSVC/CRT que se queira incorporar.

Requer Visual Studio com a carga de trabalho C++ (e as ferramentas ARM64 para `-Arch arm64`).
O empacotamento normal (`build_w11_*.ps1`) NAO precisa de compilador.

## Linux (.run)

`make_run.sh <id> <exe_rel> <src_parent> <src_name> <out.run>` gera
`run_header.sh` (com `@ID@` e `@EXE_REL@` preenchidos) + payload tar.gz.
O payload leva um manifesto `.nmr5-manifest` (tamanho e caminho de cada arquivo). A cada execucao o cabecalho
confere a pasta `${XDG_CACHE_HOME:-~/.cache}/nmr5_rtu/<id>-<sha12>` contra o manifesto (um `find`, sem processo por
arquivo); se faltar ou mudar algum arquivo, extrai de novo. Depois apaga as extracoes antigas do mesmo app que nao
estao em uso e faz `exec` do app.
Para forcar nova extracao: apagar `~/.cache/nmr5_rtu`.
