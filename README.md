# NMR5 RTU BitByte (Java)

[![Latest Release](https://img.shields.io/github/v/release/mauriciomenon/NMR5_RTU_BitByte_Java?display_name=release)](https://github.com/mauriciomenon/NMR5_RTU_BitByte_Java/releases/latest)
![Builds](https://img.shields.io/badge/builds-local%20%2B%20on-demand-blue)

Ferramenta de mesa (Java/Swing) para quem trabalha com o SCADA NMR5 (IEC 60870-5-101/104): converte o
endereco de pontos digitais entre BITBYTE (endereco IEC, coluna BITBYT do banco) e PNTNO (ponto NM), calcula pontos
analogicos (Raw Counts BIAS/SCALE) e mostra tabelas de consulta das UTRs (localizacao, canais e protocolos) e do
codigo de cores dos cabos. A mesma ferramenta existe em
Python, C++, Rust e Web (`nmr5-rtu-bitbyte-python`, `nmr5-rtu-bitbyte-cpp`, `nmr5-rtu-bitbyte-rust`,
`nmr5-rtu-bitbyte-web`), com as mesmas funcoes: sao cinco apps NMR5. As versoes Java, Python e C++ podem ficar
instaladas juntas.

Versao atual: 8.0.1 (fonte unica: `gradle.properties`, chave `projVersion`; um teste falha se o README divergir).
Historico: [CHANGELOG.md](CHANGELOG.md).

## Build rapido

Na raiz do repo, com tudo commitado. Um comando por sistema: compila, roda os testes, gera os pacotes e so no
fim troca a pasta de produtos.

| Sistema | Comando | Produtos | Ultima conferencia |
|---|---|---|---|
| Windows 11 amd64 | `pwsh -NoProfile -File .\build_w11_amd64.ps1` | `dist\w11\amd64\`: `.jar`, `.exe` e `.zip` (runtime minimo e completo), instalador | 2026-11-26, 1 min 52 s |
| Windows 11 arm64 | `pwsh -NoProfile -File .\build_w11_arm64.ps1` | `dist\w11\arm64\` | so em maquina arm64 |
| Debian 13 amd64 (do Windows, via WSL) | `pwsh -NoProfile -File .\build_debian_amd64_wsl.ps1` | `dist\debian\amd64\` | nao rodado nesta versao |
| Debian 13 amd64 / arm64 | `./build_debian_amd64.sh` / `./build_debian_arm64.sh` | `dist/debian/<arch>/` | nao rodado nesta versao |
| macOS arm64 / amd64 | `./build_macos_arm64.sh` / `./build_macos_amd64.sh` | `dist/macos/<arch>/` | nao testado (sem Mac) |

Windows: nada instalado (o comando baixa o JDK e o NSIS para `.tools\`). Limpar: `pwsh -NoProfile -File
.\clean.ps1`. Detalhes: `README-BUILD.txt`.

## Como baixar e qual arquivo escolher

Pagina de download: https://github.com/mauriciomenon/NMR5_RTU_BitByte_Java/releases/latest (secao "Assets").
`SHA256SUMS.txt` traz o SHA-256 de cada arquivo. So o JAR precisa de Java instalado; os outros levam o Java junto.

| Para quem | Arquivo | Como usar |
|-----------|---------|-----------|
| Windows 11 x64, sem instalar (recomendado) | `nmr5-rtu-bitbyte-java-<versao>-w11-amd64-runtime-minimo.exe` (~36 MB) | Duplo clique. Nao pede administrador. Na primeira vez extrai o app (~50 MB) para `%LOCALAPPDATA%\NMR5_RTU_cache` e demora alguns segundos; depois abre direto |
| Windows 11 x64, se o "minimo" nao abrir | `nmr5-rtu-bitbyte-java-<versao>-w11-amd64-runtime-completo.exe` (~50 MB) | Igual, com o Java completo (~120 MB no cache) |
| Windows 11 x64, pasta portatil | `nmr5-rtu-bitbyte-java-<versao>-w11-amd64-runtime-minimo.zip` (ou `-runtime-completo.zip`) | Extrair em qualquer pasta (pode ter espaco e acento) e abrir `nmr5-rtu-bitbyte-java\nmr5-rtu-bitbyte-java.exe`. Nao pede administrador |
| Windows 11 x64, instalado | `nmr5-rtu-bitbyte-java-<versao>-w11-amd64-installer.exe` (~33 MB) | Pede administrador. Instala em `C:\Program Files\NMR5 RTU BitByte (Java)`, cria o atalho no menu Iniciar e a entrada em Configuracoes > Apps (desinstalar por la). Instalar uma versao nova por cima atualiza a anterior; remove sozinho o "BitByte" 7.0.x |
| Debian 13 amd64, sem instalar | `nmr5-rtu-bitbyte-java-<versao>-debian-amd64.run` (~40 MB) | `chmod +x` no arquivo e executar. Extrai para `~/.cache/nmr5_rtu` na primeira vez |
| Debian 13 amd64, pacote | `nmr5-rtu-bitbyte-java-<versao>-debian-amd64.deb` (~36 MB) | `sudo apt install ./nmr5-rtu-bitbyte-java-<versao>-debian-amd64.deb`; abrir pelo menu "NMR5 RTU BitByte (Java)" ou pelo comando `nmr5-rtu-bitbyte-java`. Substitui os pacotes antigos `bibyte` e `bitbyte` |
| Debian 13 amd64, pasta | `nmr5-rtu-bitbyte-java-<versao>-debian-amd64.zip` (~40 MB) | Extrair e executar `nmr5-rtu-bitbyte-java/bin/nmr5-rtu-bitbyte-java` |
| Qualquer sistema com Java 25+ | `nmr5-rtu-bitbyte-java-<versao>.jar` (~2,0 MB) | `java -jar nmr5-rtu-bitbyte-java-<versao>.jar` (Java: ver [Runtimes](#runtimes)) |

- Os releases trazem Windows 11 x64, Debian 13 amd64 e o JAR. Windows arm64, Debian arm64 e macOS tem atalho de
  build (ver "Build rapido"), mas so entram no release quando gerados num host daquele sistema.
- Os `.exe` nao tem assinatura de codigo: o SmartScreen pode mostrar "O Windows protegeu o computador"; clicar em
  "Mais informacoes" e depois em "Executar assim mesmo".
- "runtime minimo" = Java reduzido com `jlink` aos modulos que o app usa; "runtime completo" = runtime padrao do
  `jpackage`. O instalador e os pacotes Debian usam o minimo.

Requisitos: Windows 11 x64 (sem Java, sem administrador, exceto o instalador) ou Debian 13 amd64 com area de
trabalho grafica. Para o JAR, Java 25 ou mais novo. Tela de 1366x768 ou maior; em area menor (ex.: 1280x720, ou
1920x1080 a 150%) a janela abre do tamanho da area util e as abas rolam com a roda do mouse.

## Linux: X11 e Wayland

O Java (Swing) desenha so por X11; numa sessao Wayland ele usa o XWayland. Sem X11, o app nao abre janela: escreve
no terminal o que falta e o comando da distribuicao, e sai com codigo 2 (no FreeBSD, a mesma mensagem sem o comando).
Exemplo (Debian sem XWayland):

```
X11 indisponivel.
Servidor X nao definido (DISPLAY)
Debian GNU/Linux 13 (trixie): sudo apt install xwayland
Ajuda: https://github.com/mauriciomenon/NMR5_RTU_BitByte_Java#linux-x11-e-wayland
```

Pacotes (bibliotecas do sistema que o Java usa; a fonte `freetype` vai junto com o app):

| Falta | Debian / Ubuntu (`apt install`) | Fedora / RHEL (`dnf install`) | Arch (`pacman -S`) | openSUSE (`zypper install`) |
|---|---|---|---|---|
| Servidor X numa sessao Wayland | `xwayland` | `xorg-x11-server-Xwayland` | `xorg-xwayland` | `xwayland` |
| `libX11.so.6` | `libx11-6` | `libX11` | `libx11` | `libX11-6` |
| `libXext.so.6` | `libxext6` | `libXext` | `libxext` | `libXext6` |
| `libXi.so.6` | `libxi6` | `libXi` | `libxi` | `libXi6` |
| `libXrender.so.1` | `libxrender1` | `libXrender` | `libxrender` | `libXrender1` |
| `libXtst.so.6` | `libxtst6` | `libXtst` | `libxtst` | `libXtst6` |

Sem sessao grafica (ex.: SSH sem `-X`) nao ha comando: abrir o app numa area de trabalho. Outras distribuicoes:
a mensagem nomeia a biblioteca que falta.

## Como usar

Uma janela com cinco abas (tambem em Exibir, Ctrl+1 a Ctrl+5), com a tela, os textos e as regras do app Rust 2.0.0.
Menus: Arquivo (Limpar filtros/calculos, Sair Ctrl+Q), Editar (Copiar Ctrl+C, Copiar tabela Ctrl+Shift+C,
Selecionar tudo Ctrl+A), Exibir (as abas e Grafico da escala Ctrl+G), Configuracoes (Tema) e Ajuda (Guia NMR5 F1,
Guia no navegador, Sobre).

### Pontos Analogicos (calculadora)

Transdutor `0-20 mA` / `4-20 mA` e faixa `Unipolar` / `Bipolar`; secao Escala com `Valor de ENG minimo`, `Valor de
ENG maximo`, `BIAS` e `SCALE` (os dois ultimos com borda de resultado); secao Valor com `Valor de ENG`, `Corrente
(mA)`, `INT16` e `HEX16`. ENG = Unidades de Engenharia (dica sobre cada rotulo). Qualquer campo recalcula os outros;
o campo digitado nunca e reescrito e um valor invalido so mostra o erro. Status: "Dentro da escala" (verde) ou "Fora
da escala (4-20 mA Unipolar)" (vermelho); erros curtos ("Valor de ENG invalido.", "INT16 fora de -32768 a 32767.",
"HEX16 fora de 0x0000 a 0xffff.", "Minimo igual ao maximo.", "BIAS igual a SCALE.", "Valor de ENG maximo fora de
-1000000000 a 1000000000.", "Resultado fora da faixa numerica."). Com a escala invalida nao ha tabela nem grafico.
Na tela os textos tem acentos.

Regra do SCADA NMR5 (planilha "Escala de conversao entre a UTR e o SCADA" e banco RANGER_SOANLG):

    eng = BIAS + (SCALE - BIAS) * INT16 / 32767        SCALE = valor de engenharia no INT16 32767
    4-20 mA: BIAS = (5*min - max)/4, SCALE = max       0-20 mA: BIAS = min, SCALE = max

- Bipolar: sempre -20..+20 mA (tipo 0-20), INT16 -32768..32767; minimo = valor em -20 mA, BIAS = valor em 0 mA.
  Escolher Bipolar seleciona 0-20 mA; escolher 4-20 mA volta para Unipolar.
- INT16 como a planilha: positivo INT(mA/20*32767); negativo no Bipolar ROUNDDOWN(mA/20*32768). Por isso
  eng -> INT16 -> eng pode diferir em 1 contagem. Digitar BIAS e SCALE (do banco) da minimo e maximo.
- Fora da escala: corrente fora da faixa do transdutor, ou INT16 digitado fora das contagens da faixa (6553 a 32767 em
  4-20 mA, 0 a 32767 em 0-20 mA). Fora de 16 bits o HEX16 mostra `--`.
- Exemplo do banco: 4-20 mA, 0..100 -> BIAS -25, SCALE 100 (abre assim).
- Grafico pequeno a direita dos campos (acompanha a calculadora) com "BIAS: b   SCALE: s   (INT16, Valor de ENG)"
  embaixo. Tabela: pontos 0% a 100% da faixa e a linha "Atual" na ordem do INT16, no maximo 4 casas decimais.
- Campos com ate 10 algarismos, como os outros apps, nunca com expoente; HEX16 em minusculas; virgula ou
  ponto decimal; HEX16 com ou sem 0x.

### Grafico da escala

Exibir > Grafico da escala (Ctrl+G) ou o botao Grafico abre a janela do grafico: valor no SCADA x INT16 (com a
corrente em mA embaixo), a reta da regra, os 5 pontos e, em vermelho, o valor atual; embaixo a faixa, min/max,
BIAS/SCALE e o "Valor Calculado". Acompanha a aba; o ponto vermelho se arrasta com o botao esquerdo, contagem a
contagem, e atualiza os campos.

### Pontos Digitais (conversor BITBYTE/PNTNO)

Uma linha por sentido, "BITBYTE -> PNTNO" e "PNTNO -> BITBYTE" (setas na tela): campo, Converter (ou Enter) e o
resultado num campo so leitura. A unica mensagem e "Entrada invalida.", a direita do resultado. Abaixo, a tabela
"Faixas definidas" (Tipo, S_F, BITBYTE, PNTNO, Equacao; d = BITBYTE - S_F) e o bloco Referencia. Regra da Secao 21
do SDRM (IEC-870-5 nao balanceado); nao vale para SEMD1, SEMD3, SEMD4, CAG60, UTRCLP, UTRs pseudo, CD-01 (4WAY),
ECCANDE e 765kV: para elas e para pontos especificos, o banco e a referencia. Exemplos: 36086 <-> 5798,
25133 <-> 4869. PNTNO impar em 0-4095 e os restos 8 a 15 de cada grupo de 16 dos blocos de 2 bits dao erro; PNTNO
7000-8192 (pseudoponto) da 0.

### Tabelas

Localizacao das UTRs (66 linhas), Canais e Protocolos (banco do SCADA: RANGER_SORTU + RANGER_SOPCP; tipo do canal
como na base, PCI = serial, TCP = rede; IP e porta na dica da linha e em "Copiar IP e porta") e Cabos (documento
6006-DC-7199-E R1; um clique, Enter ou Espaco numa linha Laranja/Violeta abre ou fecha os 9 condutores).

- Busca so em Localizacao das UTRs: "Buscar na tabela" filtra as linhas por qualquer coluna, sem diferenciar
  maiusculas nem acentos ("forca" acha "Casa de Forca" com cedilha); aparece "Filtro ativo"; o "x" do campo limpa.
  "Ir" (ou Enter) marca as celulas encontradas pela cor do texto; Editar > Copiar copia as marcadas.
- Ordenar: clique no cabecalho (UTRs, canais e cabos; numeros por valor, `127,6` inclusive); de novo inverte.
- Copiar: clique numa celula seleciona; duplo clique copia. Clique direito na celula: Copiar valor, Copiar linha,
  Copiar tabela (e Copiar IP e porta nos canais IEC 104); no cabecalho: Copiar cabecalho, Copiar tabela. TAB ou
  quebra de linha dentro de um valor vira espaco; as marcas da tela ("*", setas dos grupos) nao vao na copia.
- Colunas espacadas pelo centro (larguras iguais; a coluna que precisa de mais fica com o que precisa), sem barra de
  rolagem visivel (a roda do mouse e as teclas rolam). Janela maximizada: o conteudo para em 1240 px, centralizado.
- Arquivo > Limpar filtros/calculos volta o conversor, a calculadora e a busca ao inicio.
- Os dados sao os mesmos `data/*.csv` dos apps Rust e Python, embutidos no jar (`resources/data/`).

### Configuracoes > Tema

Gruvbox, Escuro, Claro, Cinza, Azul, Dracula e Rust (o padrao numa primeira execucao), os mesmos nomes e cores do
app Rust; o quadradinho a direita das abas passa para o proximo tema. O tema escolhido fica nas preferencias Java do
usuario (chave `tema`, valor como no Rust: `rust`, `gruvbox`...) e volta na proxima execucao: no Windows,
`HKEY_CURRENT_USER\Software\JavaSoft\Prefs\nmr5-rtu-bitbyte-java` do registro; no Linux,
`~/.java/.userPrefs/nmr5-rtu-bitbyte-java/`. Um tema gravado pela 7.x volta como Rust. Desinstalar nao apaga a chave.

### Ajuda > Guia NMR5

Abre o guia comum dos apps NMR5 em janela propria (nao bloqueia a principal; abrir de novo traz a mesma janela), uma
pagina clara em todos os temas, com "Abrir no navegador" no alto a direita. Ajuda > Guia no navegador grava a copia
web (texto selecionavel) em `%LOCALAPPDATA%\NMR5\guia` (Linux: `~/.local/state/nmr5/guia`) e abre no navegador. O
conteudo (`resources/guia/`) e gerado fora deste repositorio, igual nos cinco apps; nao editar aqui.

### Ajuda > Sobre

Janela propria (600 x 412; OK, Enter ou Esc fecham): nome, "Versao <versao> - commit <hash> - <data>" (so `dev` fora
do build oficial), funcao, versao do Java, autor, licenca e os links do codigo no GitHub e no GitLab.
Titulo da janela principal: `NMR5 RTU BitByte <versao> - Java`; das outras: `<nome> - NMR5 RTU BitByte`.

### Registro de erro

O exe nao tem console: um erro interno (hora, versao, thread e pilha) e os avisos do Swing vao para
`%LOCALAPPDATA%\NMR5\nmr5-rtu-bitbyte-java-erro.log` (Linux: `$XDG_STATE_HOME/nmr5/` ou `~/.local/state/nmr5/`). O
app segue; fecha so por falta de memoria, invariante quebrada ou falha antes de abrir a janela.

## Versoes testadas

- Windows 11 Pro x64 (build 26300), tela 1920x1200 a 100%, 2026-11-26 (8.0.0): build oficial, testes, varredura
  de dados pessoais dos produtos e capturas nativas do app do zip (runtime minimo) nos temas Rust e Gruvbox (cinco
  abas, menus Editar, Exibir e Configuracoes > Tema, clique direito, Sobre, Grafico, Guia, troca de tema com o app
  aberto), lado a lado com o app Rust 2.0.0 nos mesmos temas.
- 2026-11-15 (7.4.x): exe unico (minimo e completo) e zip abertos de uma pasta com espaco e acento; instalador 7.4.0
  (com administrador) por cima do 7.3.0; a desinstalacao remove pasta, atalho e entrada do registro. O instalador
  da 8.0.0 usa o mesmo script e nao foi instalado nesta rodada.
- Java embutido: Eclipse Temurin 25.0.5+8. JAR: Temurin 25.0.5+8.
- Debian 13 amd64 (WSL), 7.x: build oficial e testes automaticos; as telas nao foram exercitadas no Linux. O pacote
  Debian da 8.0.0 nao foi gerado.

## Limitacoes conhecidas

- Exe unico: as pastas de cache das versoes ate 7.3.0 em `%LOCALAPPDATA%\NMR5_RTU_cache` (nome
  `nmr5-rtu-bitbyte-java-7.x.x-...`) nao sao apagadas sozinhas; podem ser apagadas a mao com o app fechado.
- Instalador: pede administrador; sem esse direito, use o exe unico ou o zip. A 7.4.1 usa o mesmo script de
  instalador da 7.4.0, testado acima; o teste de atualizacao nao foi repetido com o instalador 7.4.1.
- Calculadora: o INT16 calculado e truncado (como nos outros apps). Por isso o INT16 do minimo (ex.: 6553 para
  4 mA em 4-20 mA), digitado de volta como INT16, da 3,999755852 mA (dentro da escala).
- Conversor: a regra nao conhece as excecoes por UTR (ver Pontos Digitais): para elas so o banco responde.
- Teclado: atalhos, Tab entre os campos e os menus pelo mouse e pelas teclas do Swing (F10, setas, Enter, Esc);
  Alt sozinho segue o comportamento do Swing, nao o do app Rust.
- Os `.exe` nao tem assinatura de codigo (SmartScreen, ver acima).

---

## Para quem mantem o codigo

Nome de exibicao: `NMR5 RTU BitByte (Java)` (tela Ajuda > Sobre, menu Iniciar, instalador, `.desktop`); titulo da
janela: `NMR5 RTU BitByte <versao> - Java`.
Slug: `nmr5-rtu-bitbyte-java` (arquivos de release, executavel, pacote `.deb`, comando no Linux).
Build, produtos e limpeza em resumo: [README-BUILD.txt](README-BUILD.txt).


## Ferramentas e versoes

Fonte unica das versoes, URLs de download e SHA-256 das ferramentas do build: `tools/versions.env`
(lido por `scripts/bootstrap-tools.sh` e `scripts/bootstrap-tools.ps1`; um teste falha se este README ou o
Gradle Wrapper divergirem do manifesto).

| Ferramenta | Versao | Para que serve | Onde esta fixada | Como atualizar |
|------------|--------|----------------|------------------|----------------|
| Windows | 11 (x64 validado localmente; arm64: rodar no proprio host) | Host do build Windows | `build_w11_amd64.ps1`, `build_w11_arm64.ps1` | -- |
| Debian | 13 "trixie" (amd64 validado localmente; arm64: rodar no proprio host) | Host do build Debian | `build_debian_amd64.sh`, `build_debian_arm64.sh` | -- |
| macOS | arm64 e amd64 (rodar no proprio Mac) | Host do build macOS | `build_macos_arm64.sh`, `build_macos_amd64.sh` | -- |
| WSL | Distro `Debian` (13.x) | Build Debian a partir do Windows | -- (ver "Build rapido") | `wsl --update`; `sudo apt upgrade` |
| JDK | Eclipse Temurin 25.0.5+8 | Compilar, testar, `jlink`, `jpackage` (Windows x64, Debian amd64/arm64, macOS arm64/amd64) | `tools/versions.env` (`JDK_*`: versao, URL da API Adoptium, SHA-256); baixado pelo atalho para `.tools/jdk-<versao>/`; toolchain em `build.gradle:12` | Trocar `JDK_VERSION`, URLs e SHA-256 no manifesto (checksums: `https://api.adoptium.net/v3/assets/release_name/eclipse/jdk-<versao>?image_type=jdk`), esta linha e `runtimes/` |
| JDK (Windows arm64) | Microsoft Build of OpenJDK 25.0.5.0.2+1 | O mesmo, no Windows arm64 (a Adoptium nao publica Temurin 25.0.5+8 para Windows aarch64) | `tools/versions.env` (`JDK_WINDOWS_ARM64_VERSION`, `_URL`, `_SHA256`) | Trocar as tres chaves (SHA-256 em `<URL>.sha256sum.txt`); remover `_VERSION` e apontar para a Adoptium quando houver Temurin |
| NSIS | 3.12 (zip portatil, x86) | Instalador `-installer.exe` do Windows | `tools/versions.env` (`NSIS_*`); baixado pelo atalho para `.tools/nsis-<versao>/`; script em `tools/nsis/installer.nsi` | Trocar `NSIS_VERSION`, `NSIS_URL` e `NSIS_SHA256` (calcular do zip do SourceForge) |
| jlink / jpackage | Os do JDK acima | Runtime minimo / app-image e `.deb` | `scripts/jlink-win.ps1:45`, `scripts/jlink-unix.sh:42` (modulos) | Rodar `jdeps --print-module-deps build/libs/nmr5-rtu-bitbyte-java-<versao>.jar` e ajustar a lista |
| Gradle Wrapper | 9.9.1 | Build (nunca Gradle global) | `tools/versions.env` (`GRADLE_*`) e `gradle/wrapper/gradle-wrapper.properties` (`distributionUrl`, `distributionSha256Sum`) | `./gradlew wrapper --gradle-version <nova> --gradle-distribution-sha256-sum <sha de services.gradle.org/distributions/gradle-<nova>-bin.zip.sha256>` e repetir no manifesto |
| JUnit | 6.1.3 (BOM) | Testes | `build.gradle` (`junit-bom`) | Trocar a versao do `junit-bom` |
| zip, fakeroot, dpkg-deb, binutils | 3.0 / 1.37 / 1.22 / 2.44 (Debian 13) | `.zip` e `.deb` no Debian; `objcopy` para o `jlink --strip-debug` | Pacotes apt (o atalho confere e imprime a linha `sudo apt install`) | `sudo apt upgrade` |
| curl (ou wget) | Do sistema | Baixar o JDK no Debian (no Windows: `Invoke-WebRequest`) | -- | -- |
| Visual Studio / MSVC | VS 2026 (18) Community, toolset 14.5x, x64 + ARM64 | SO para recompilar o launcher `tools/sfx` (opcional) | `tools/sfx/build_launcher.ps1` (acha via vswhere) | Atualizar o VS e rodar `build_launcher.ps1` |
| Launcher SFX | Pre-compilado, `/MT` | `.exe` de arquivo unico | `tools/sfx/bin/nmr5_sfx_launcher-<arch>.exe` | `tools/sfx/build_launcher.ps1 -Arch amd64` e `-Arch arm64` |
| WiX Toolset | Nao usado por padrao | So para `packageWinExe` / `packageWinMsi` (opcionais) | -- | -- |
| Launch4j | Nao usado por padrao | So para `packageWinSlimAll` (opcional, `LAUNCH4J_EXE`) | `scripts/launch4j-win.ps1` | -- |
| Ant | Legado | Tags antigas (<= v1.9.0) | `legado_java8/build.xml`, `scripts/get-build-config.sh` | Nao atualizar |
| CI: imagem | `ubuntu-26.04` | GitHub Actions | `.github/workflows/*.yml` | Editar `runs-on` |
| CI: Java | Temurin 25 (ultima 25.x do `setup-java`) | GitHub Actions | `.github/workflows/*.yml`, `scripts/get-build-config.sh:23` | Editar `java-version` |
| CI: actions/checkout | v7.0.1 `3d3c42e5aac5ba805825da76410c181273ba90b1` | Checkout | `.github/workflows/*.yml` | Trocar SHA + comentario da tag |
| CI: actions/setup-java | v6.2.0 `77dd5b2ce225ea11469928ac317850245a74ae78` | JDK no CI | `.github/workflows/*.yml` | Trocar SHA + comentario da tag |
| CI: gradle/actions/setup-gradle | v6.4.1 `8da46b539cd8fe6ab27ca75128919a18d757604c` | Gradle no CI | `.github/workflows/*.yml` | Trocar SHA + comentario da tag |
| CI: softprops/action-gh-release | `b4309332981a82ec1c5618f44dd2e27cc8bfbfda` | Publicar release (so disparo manual) | `release-build.yml`, `publish-release.yml` | So SHAs da allowlist do repo (Settings > Actions > General); atualizar a allowlist antes de trocar o SHA |

Nao usados neste repositorio: Qt, Python, uv, PyInstaller, Nuitka, CMake, Ninja, gcc (o app e Java puro).

## Build rapido

Um atalho por SO + arquitetura, na raiz. Cada um confere o host (sai com codigo 2 se nao bater; nao ha build cruzado),
prepara as ferramentas fixadas em `tools/versions.env` (baixa o JDK para `.tools/`, confere o SHA-256 e imprime caminho e
versao de cada ferramenta; sai com codigo 3 e imprime o comando exato se faltar algo que so o usuario pode instalar),
limpa os temporarios (`build/` exceto `build/release/` e `.gradle/`, antes e depois do build), compila, roda os testes e gera
TODOS os distribuiveis em `dist/<os>/<arch>/`, listando os produtos com tamanho.

| Atalho | Host | Produz em | Produtos |
|--------|------|-----------|----------|
| `.\build_w11_amd64.ps1` | Windows 11 x64 | `dist\w11\amd64\` | 2 `.exe` de arquivo unico (runtime minimo e completo), 2 `.zip`, instalador NSIS `-installer.exe`, JAR |
| `.\build_w11_arm64.ps1` | Windows 11 arm64 (JDK: Microsoft Build of OpenJDK, ver tabela acima) | `dist\w11\arm64\` | Idem (rodar no proprio host) |
| `./build_debian_amd64.sh` | Debian 13 amd64 | `dist/debian/amd64/` | `.run`, `.zip`, `.deb` (runtime minimo), JAR |
| `./build_debian_arm64.sh` | Debian 13 arm64 | `dist/debian/arm64/` | Idem (rodar no proprio host) |
| `./build_macos_arm64.sh` | macOS arm64 | `dist/macos/arm64/` | `.dmg` e `.zip` com `nmr5-rtu-bitbyte-java.app` (runtime minimo, sem assinatura Developer ID), JAR (rodar no proprio Mac) |
| `./build_macos_amd64.sh` | macOS amd64 (Intel) | `dist/macos/amd64/` | Idem (rodar no proprio host) |

Requisitos a partir de um clone limpo (nenhum JDK ou Gradle instalado no sistema e usado):

- Windows: nada alem do Windows 11 e de internet no primeiro build (JDK ~135 MB e NSIS ~2 MB para `.tools/`, Gradle e JUnit para
  `%USERPROFILE%\.gradle`). Sem WiX, sem Launch4j, sem compilador. Nada e instalado nem alterado no PATH/registro.
  Se o PowerShell bloquear scripts: `powershell -ExecutionPolicy Bypass -File .\build_w11_amd64.ps1`.
- Debian: `sudo apt install git curl zip fakeroot binutils` (o atalho confere e imprime esta linha se faltar algo; o JDK vai para `.tools/`).
- macOS: nada a instalar (o JDK vai para `.tools/`; `ditto` e `hdiutil` sao do sistema). Roda no bash 3.2 do sistema.
- Apagar `.tools/` so forca um novo download; o atalho nunca apaga essa pasta.
- Debian via WSL (a partir do Windows): `wsl -d Debian -- bash -lc 'cd ~/src/NMR5_RTU_BitByte_Java && ./build_debian_amd64.sh'`
  (clonar no disco do Linux; na pasta do Windows, `/mnt/c/...` ou por link, o atalho e o `packageDebianDist` recusam
  com codigo 2: misturaria `.tools`, `.gradle`, `build` e `dist` com o build Windows e o `dpkg-deb` rejeita as
  permissoes 777 do disco do Windows).
- O atalho recusa arvore com alteracoes nao commitadas (codigo 2) e imprime o commit usado. Os produtos sao gerados em
  `dist/.stage/` e so substituem `dist/<os>/<arch>/` depois de build, testes e pacotes concluidos.

Comandos Gradle do dia a dia:

| Comando | O que faz |
|--------|-----------|
| `./gradlew build` | Compilar + testar (JAR em `build/libs/`) |
| `./gradlew run` | Executar a aplicacao |
| `./gradlew test` | Rodar testes |
| `./gradlew packageWinDist` / `packageDebianDist` / `packageMacDist` | So os distribuiveis do host em `dist/<os>/<arch>/` (usado pelos atalhos) |
| `./gradlew prepareRelease` | Coletar JAR + pacote do host em `build/release/<versao>/` (usado pelos workflows manuais) |

Launchers para rodar o JAR de `build/libs/` (requerem Java 25): `scripts/variants/bitbyte.sh` (Linux/macOS/WSLg) e
`scripts\variants\bitbyte.ps1` (Windows). Na raiz ficam so os atalhos de build por sistema/arquitetura e `clean`.

Tarefas opcionais (ferramentas extras, fora dos atalhos):

| Tarefa | Requer | Saida |
|--------|--------|-------|
| `./gradlew packageWinExe` / `packageWinMsi` | WiX Toolset | `build/native/win/<arch>/exe/` ou `msi/` |
| `./gradlew packageWinSlimAll` | Launch4j (`LAUNCH4J_EXE`) | `build/native/win/<arch>/slim/` |
| `./gradlew jlinkWin` | -- | `build/native/win/<arch>/slim/jre/` (runtime minimo) |
| `./gradlew packageMacDmg` | macOS, `jpackage` no PATH | `build/native/mac/<arch>/*.dmg` (runtime completo; o atalho usa `packageMacDist`) |
| `./gradlew packageDeb` | Linux + fakeroot | `build/native/linux/<arch>/deb/*.deb` (runtime completo; usado pelos workflows manuais) |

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
| Cores de fios (cabos de UTR) | Documento Itaipu `6006-DC-7199-E R1`, "Tabla de correspondencia para diagramas de interconexiones - cables para TADMIC y SCADA", copia em `docs/6006-DC-7199-E_R1.pdf`; dados em `resources/data/cable_rows.csv` | `DataTest` fixa as linhas agrupadas e os 54 condutores do documento |
| Localizacao das UTRs | Configuracao do SCADA NMR5 (UTRs e seus canais/enlaces de comunicacao); nao ha documento publicado; `resources/data/rtu_rows.csv` (o mesmo CSV dos apps Rust e Python) | Logic = `RTUNUM` e Link = `PHYADD` conferidos com o banco do SCADA nas UTRs IEC 60870-5-101; UTR506 e UTR506-1 usam IEC 60870-5-104 e mantem o Link historico. SEMD1 e SEMD3 (66 linhas no total) so tem Logic e Link: os campos de localizacao nao existem no banco e aparecem como `-` |
| Canais e protocolos das UTRs | Banco do SCADA (`docs/banco_scada`: `RANGER_SORTU` + `RANGER_SOPCP`), gerada em `resources/data/rtu_channel_rows.csv` por `uv run --no-project python tools/gen_rtu_channel_table.py` | `DataTest` compara as 66 linhas com o extrato do banco e fixa UTR501, UTR506, UTR506-1 e SEMD3 |

Ao alterar uma tabela, cite a fonte aqui e atualize o teste correspondente.

## Estrutura do Repositorio

```
NMR5_RTU_BitByte_Java/
|-- src/nmr5/                     # Logica sem Swing, modulos do app Rust (App, Analog, Bitbyte, Data, Search,
|                                 #   Layout, Theme, Display)
|-- src/nmr5/ui/                  # Tela Swing: Main (janela, menus, abas), AnalogTab, DigitalTab, TableTab,
|                                 #   DataTable, Chart, About, GuideWindow, Ui (medidas), Look (visual sobre o Metal)
|-- src/bitbyte, operacoes, rtu_location, utils  # Tela 7.x, fora do build (aguarda aprovacao para remover)
|-- resources/data/*.csv          # UTRs, canais e cabos (os mesmos CSV dos apps Rust e Python)
|-- resources/guia/               # Guia NMR5 (guia.html + img; web/ = copia para o navegador)
|-- test/nmr5/                    # Testes (JUnit): vetores do Rust, extrato do banco, documento 6006
|-- docs/banco_scada/             # Extrato do banco do SCADA (fonte de rtu_channel_rows.csv)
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
|-- clean.ps1 / clean.sh           # Limpeza (ver README-BUILD.txt)
|-- scripts/variants/              # Launchers do JAR para desenvolvimento (bitbyte.sh / bitbyte.ps1)
|-- legado_java8/                  # Java 8 legado fora do build (Bitbyte/, build.xml Ant, nbproject/, jars JDK 8, XMLs Launch4j)
`-- .github/workflows/             # CI/CD
```

---

## Releases e Artefatos

Cada release no GitHub inclui (texto do release = `RELEASE-NOTES-v<versao>.md`):

| Artefato | Descricao |
|----------|-----------|
| `nmr5-rtu-bitbyte-java-<versao>.jar` | JAR universal (multiplataforma, ~2,0 MB) |
| `nmr5-rtu-bitbyte-java-<versao>-w11-amd64-runtime-minimo.exe` / `-runtime-completo.exe` | Windows, arquivo unico (gerados por `build_w11_amd64.ps1`) |
| `nmr5-rtu-bitbyte-java-<versao>-w11-amd64-runtime-minimo.zip` / `-runtime-completo.zip` | Windows, pasta do app zipada |
| `nmr5-rtu-bitbyte-java-<versao>-w11-amd64-installer.exe` | Windows, instalador NSIS (runtime minimo) |
| `nmr5-rtu-bitbyte-java-<versao>-debian-amd64.run` / `.zip` / `.deb` | Debian (gerados por `build_debian_amd64_wsl.ps1` ou `build_debian_amd64.sh`) |
| `SHA256SUMS.txt` | Checksums SHA-256 de todos os arquivos acima |

Os atalhos tambem geram Windows e Debian `arm64` e macOS (`.dmg`/`.zip`, sem assinatura Developer ID nem
notarizacao), que so entram no release quando gerados num host daquele sistema. Tudo e gerado LOCALMENTE, em cada
host, pelo atalho `build_<os>_<arch>`, e anexado a mao; o GitHub Actions nao gera pacotes. O `prepareRelease` do
Gradle (fluxo antigo) tambem cria um `nmr5-rtu-bitbyte-java-latest.jar` em `build/release/`, que nao e anexado.

### Processo de Release

```bash
# 1. Em cada host (Windows, Debian, Mac; amd64 ou arm64): build local completo (ver "Build rapido")
./build_debian_amd64.sh        # ou build_w11_amd64.ps1, build_macos_arm64.sh, ...

# 2. Criar a tag (v + projVersion do gradle.properties) e o release
git tag -a v<versao> -m "v<versao>: release notes here"
git push origin v<versao>
gh release create v<versao> --title "v<versao>" --notes-file RELEASE-NOTES-v<versao>.md

# 3. Anexar so os produtos desta versao de cada host (--clobber substitui um arquivo de mesmo nome)
gh release upload --clobber v<versao> dist/<os>/<arch>/nmr5-rtu-bitbyte-java-<versao>*
```

O `SHA256SUMS.txt` do release e gerado a mao com todos os arquivos anexados (passo 6 de
[RELEASE-DISTRIBUTION.md](RELEASE-DISTRIBUTION.md)); nenhum script o gera.

## Builds Legados (JDK 8)

A pasta `legado_java8/release/compilacao/` contem builds compilados com JDK 8 para
garantia de compatibilidade com instalacoes antigas de Java.

| Arquivo | Build | Uso |
---------|-------|-----|
| `BiByte-ant-compilacao-20260424-1646.jar` | Apache Ant + JDK 8 | Referencia -- rodar com `java -jar` em PCs com JDK 8 |
| `BiByte-gradle-compilacao-20260424-1646.jar` | Gradle + JDK 8 | Referencia -- rodar com `java -jar` em PCs com JDK 8 |

Estes JARs **nao sao** a versao atual. Use-os apenas se o JAR da
release mais recente falhar em instalacoes legadas.

---

## CI (GitHub Actions)

Regra do repositorio: builds e pacotes sao gerados localmente (atalhos da raiz). O GitHub Actions so roda checagens
leves no Linux; nenhum workflow empacota sozinho, nem roda em Windows, macOS ou arm.

- **`ci.yml`**: Build + testes em push/PR para `main` (Linux, sem empacotar).
- **`publication_check.yml`**: Em push/PR para `main` e disparo manual (Linux, sem build): autoria noreply do dono,
  commits sem credito de IA, nenhum `.env`/chave versionado, nenhum caminho com nome de usuario nem termo pessoal.
- **`release-build.yml`**: So disparo manual (`-f tags=v<versao>`); nao dispara em tag nem em release publicado.
  Caminho so-Linux (JAR + DEB) para uma tag existente.
  - Tags legadas (v1.0.x, v1.1.x): build via Ant + Java 8.
  - Tags v1.8.x/v1.9.0: build via Ant + Java 17.
  - Tags v1.9.1+, v2.x, v7.x: build via Gradle Wrapper + Java 25.
  - Faz checkout da tag informada (nao do branch) e publica nela.
- **`publish-release.yml`**: So disparo manual; mesmo caminho so-Linux para uma tag.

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
| v7.0.5 | Gradle Wrapper | 25 | Tabela de cabos corrigida (6006-DC-7199-E R1), build reproduzivel com JDK baixado e conferido |
| v7.1.0 | Gradle Wrapper | 25 | Renomeado para NMR5 RTU BitByte (Java) / `nmr5-rtu-bitbyte-java`, tela Sobre, `.run` com manifesto |
| v7.2.0 | Gradle Wrapper | 25 | Calculadora analogica, tabela de canais e protocolos, SEMD1/SEMD3, grupos de cabos que abrem, gramatica unica dos campos numericos |
| v7.3.0 | Gradle Wrapper | 25 | Copiar valor, copiar linha (com ou sem cabecalho) e pesquisa em todas as tabelas |
| v7.4.0 | Gradle Wrapper | 25 | Menu Configuracoes com 6 temas gravados, Sobre com build e data, menu Editar, avisos do conversor, CSV externo, colunas sem corte |
| v7.4.1 | Gradle Wrapper | 25 | Linha selecionada legivel nos 6 temas; janela de tabela limitada a area util da tela; README para quem recebe o programa |
| v7.4.2 | Gradle Wrapper | 25 | SCALE da calculadora corrigido (valor em INT16 32767, como o SCADA) |
| v7.5.0 | Gradle Wrapper | 25 | Calculadora no formato da planilha: transdutor, unipolar/bipolar, BIAS/SCALE -> faixa, campos que recalculam sem apagar, tabela de 5 pontos, grafico; titulo curto; Sobre com links |
| v7.6.0 | Gradle Wrapper | 25 | Conversor digital: quatro blocos de 2 bits inteiros da Secao 21 do SDRM (36086 dava erro), nomes BITBYT/PNTNO do banco, tabela de faixas na tela; licenca GPL v2 ou posterior |
| v7.7.0 | Gradle Wrapper | 25 | SCALE = Range sup direto (teste da faixa extrema), textos novos do alcance do SOSTAT, sem rodape com nome, Guia NMR5 revisado, grafico com eixo ENG |
| v8.0.0 | Gradle Wrapper | 25 | Interface e estrutura do app Rust 2.0.0: cinco abas, visual proprio sobre o Swing, 7 temas, textos com acentos, dados num CSV embutido, registro de erro; Java 8 em legado_java8/ |
| **v8.0.1** | **Gradle Wrapper** | **25** | **Correcoes de calculo da calculadora, as mesmas nas cinco versoes, e defeitos de tela: ver `CHANGELOG.md`** |

---

## Build 100% Offline

Apos o primeiro build (que baixa dependencias JUnit):
```bash
./gradlew build --offline
```

---

## Observacoes

- O JAR e multiplataforma -- roda em qualquer SO/arquitetura com JVM 25+.
- `legado_java8/` guarda o Java 8 antigo (snapshot `Bitbyte/`, build Ant `build.xml`, NetBeans `nbproject/`, jars
  JDK 8 e XMLs do Launch4j), fora do build ativo. NAO usar como fonte.
- Empacotamento nativo (`jpackage`) requer JDK completo; os atalhos usam o JDK de `.tools/` (nao depende do PATH nem de `JAVA_HOME`).

## Licenca

Licenca: GPL v2 ou posterior (SPDX `GPL-2.0-or-later`; texto em [LICENSE](LICENSE), que vai tambem no JAR, nos zips,
no exe unico, no instalador e nos pacotes Debian). O Java embutido mantem a licenca
dele (ver `runtimes/README.md`).

## Regras do Repositorio

- **ASCII only**: nenhum caractere acentuado, cedilha ou especial em arquivos tracked.
- **Branch lock**: sempre verificar e perguntar em que branch esta antes de trabalhar. NAO mudar de branch a menos que solicitado.
- **Artifacts de build nunca commitados**: `build/`, `dist/`, `release/` estao em `.gitignore`.
- **Produtos vs temporarios**: os atalhos de build gravam os PRODUTOS (JAR, EXE, zip, run, deb) em `dist/<os>/<arch>/` e o `prepareRelease` em `build/release/<version>/`; ambos devem ser SUBIDOS ao GitHub release. Clean aplica-se APENAS a temporarios (classes, tmp, test-results). NUNCA apagar produtos.
- **Pos-build obrigatorio**: apos gerar produtos, verificar que estao no destino correto ANTES de qualquer clean.
- **MDs oficiais**: apenas `README.md`, `CHANGELOG.md`, `RELEASE-DISTRIBUTION.md` e `RELEASE-NOTES-*.md` no root (mais `runtimes/README.md` e `tools/sfx/README.md`). Outros MDs so com solicitacao.
- **Config de ferramentas/IA**: pastas e arquivos comecando com `.` (exceto `.git*`, `.github/`) nao tracked.
