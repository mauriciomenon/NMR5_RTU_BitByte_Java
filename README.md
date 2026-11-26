# NMR5 RTU BitByte (Java)

[![Latest Release](https://img.shields.io/github/v/release/mauriciomenon/NMR5_RTU_BitByte_Java?display_name=release)](https://github.com/mauriciomenon/NMR5_RTU_BitByte_Java/releases/latest)
![Builds](https://img.shields.io/badge/builds-local%20%2B%20on-demand-blue)

Ferramenta de mesa (Java/Swing) para quem trabalha com o SCADA NMR5 (IEC 60870-5-101/104): converte o endereco de
pontos digitais entre BITBYT (endereco IEC) e PNTNO (ponto NM), calcula pontos analogicos (Raw Counts BIAS/SCALE) e mostra tabelas
de consulta das UTRs (localizacao, canais e protocolos) e do codigo de cores dos cabos. A mesma ferramenta existe em
Python, C++, Rust e Web (`nmr5-rtu-bitbyte-python`, `nmr5-rtu-bitbyte-cpp`, `nmr5-rtu-bitbyte-rust`,
`nmr5-rtu-bitbyte-web`), com as mesmas funcoes: sao cinco apps NMR5. As versoes Java, Python e C++ podem ficar
instaladas juntas.

Versao atual: 7.7.0 (fonte unica: `gradle.properties`, chave `projVersion`; um teste falha se o README divergir).
Historico: [CHANGELOG.md](CHANGELOG.md).

## Build rapido

Na raiz do repo, com tudo commitado. Um comando por sistema: compila, roda os testes, gera os pacotes e so no
fim troca a pasta de produtos.

| Sistema | Comando | Produtos | Ultima conferencia |
|---|---|---|---|
| Windows 11 amd64 | `pwsh -NoProfile -File .\build_w11_amd64.ps1` | `dist\w11\amd64\`: `.jar`, `.exe` e `.zip` (runtime minimo e completo), instalador | 2026-11-24, 1 min 34 s |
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
| Qualquer sistema com Java 25+ | `nmr5-rtu-bitbyte-java-<versao>.jar` (~1,7 MB) | `java -jar nmr5-rtu-bitbyte-java-<versao>.jar` (Java: ver [Runtimes](#runtimes)) |

- Os releases trazem Windows 11 x64, Debian 13 amd64 e o JAR. Windows arm64, Debian arm64 e macOS tem atalho de
  build (ver "Build rapido"), mas so entram no release quando gerados num host daquele sistema.
- Os `.exe` nao tem assinatura de codigo: o SmartScreen pode mostrar "O Windows protegeu o computador"; clicar em
  "Mais informacoes" e depois em "Executar assim mesmo".
- "runtime minimo" = Java reduzido com `jlink` aos modulos que o app usa; "runtime completo" = runtime padrao do
  `jpackage`. O instalador e os pacotes Debian usam o minimo.

Requisitos: Windows 11 x64 (sem Java, sem administrador, exceto o instalador) ou Debian 13 amd64 com area de
trabalho grafica. Para o JAR, Java 25 ou mais novo. Tela de 1366x768 ou maior.

## Linux: X11 e Wayland

O Java (Swing) desenha so por X11; numa sessao Wayland ele usa o XWayland. Sem X11, o app nao abre janela: escreve
no terminal o que falta e o comando da distribuicao, e sai com codigo 2. Exemplo (Debian sem XWayland):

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

### Janela principal: Conversor BITBYT/PNTNO

Um campo, `BITBYT (endereco IEC) ou PNTNO (ponto NM)`: os nomes sao os das colunas da tabela SOSTAT do banco e do
SDRM. Digitar o numero e clicar `BITBYT -> PNTNO` (ou Enter) ou `PNTNO -> BITBYT`; `Limpar` volta ao inicio. O
resultado aparece com o rotulo (ex.: `PNTNO do BITBYT 36086` = `5798`; pode ser selecionado e copiado) e, quando ha,
a mensagem embaixo: `Erro: Entrada invalida ou fora das faixas do SDRM.`, `Resultado: Faixa 0-2047: mesmo numero
(analogico, SOANLG).`, `Resultado: Bloco 2WAY sem timestamp (Secao 21). Se for analogico (SOANLG): BITBYT = PNTNO.`
(PNTNO 0-2047 no sentido `PNTNO -> BITBYT`) ou `Aviso: Faixa de pseudo ponto: BITBYT 0
nas UTRs padrao. SEMD1, SEMD3 e SEMD4 tem pontos reais aqui.` A tabela `Faixas aceitas pelo conversor` fica na
propria janela:

| Tipo | BITBYT (endereco IEC) | PNTNO (ponto NM) | Regra |
|---|---|---|---|
| Analogico | 0-2047 | 0-2047 | PNTNO = BITBYT (so BITBYT -> PNTNO) |
| 2WAY sem timestamp | 10000-11023 | 0-2046 | PNTNO = (BITBYT - 10000) x 2 |
| 2WAY com timestamp | 15000-16023 | 2048-4094 | PNTNO = (BITBYT - 15000) x 2 + 2048 |
| 4WAY sem timestamp | 20000-20255 | 4096-4599 | d = BITBYT - 20000; PNTNO = int(d/8) x 16 + d mod 8 + 4096 |
| 4WAY com timestamp | 25000-25255 | 4608-5111 | d = BITBYT - 25000; PNTNO = int(d/8) x 16 + d mod 8 + 4608 |
| LACH sem timestamp | 33000-33255 | 5120-5623 | d = BITBYT - 33000; PNTNO = int(d/8) x 16 + d mod 8 + 5120 |
| LACH com timestamp | 36000-36255 | 5632-6135 | d = BITBYT - 36000; PNTNO = int(d/8) x 16 + d mod 8 + 5632 |
| Pseudo ponto | - | 7000-8192 | PNTNO -> BITBYT da 0 |

- Fora dessas faixas aparece o erro, inclusive PNTNO impar em 0-4095, PNTNO 6144-6999 e, nos blocos de 2 bits, os
  pontos 8 a 15 de cada grupo de 16 (so os 8 primeiros tem endereco). Com/sem timestamp e o nome do bloco no SDRM; o
  SOETYP do ponto esta no banco.
- Alcance (nota da tela: `Regra do SDRM Secao 21. Para um ponto especifico, o banco e a referencia.`; o `?` mostra
  o resumo das excecoes): Regra da Secao 21 do SDRM (IEC-870-5 nao balanceado). Vale para as UTRs padrao, mas ha
  pontos divergentes tambem nelas (ex.: UTR670-1): para um ponto especifico, consultar o banco. Nao vale para SEMD1, SEMD3, SEMD4, CAG60 e UTRCLP (numeracao propria: consultar o banco), nem para
  UTRs pseudo (CCR*, UTRRTC*, UTRDTS*, UTRCMD, UTRDUP, UTRIDB, UTRIBCAL, AGC*, STAUTR: BITBYT = 0). Nas UTRs CD01,
  ECCANDE (em parte), 765kV-P e 765kV-A os pontos 4WAY usam PNTNO = 4096 + 2 x (BITBYT - 25000). Na faixa de pseudo
  ponto, SEMD1, SEMD3 e SEMD4 tem pontos reais com BITBYT preenchido: so o banco responde.
- Ate a 7.5.0 a tela chamava o BITBYT de "PTNO" e o PNTNO de "BitByte"; os numeros sao os mesmos.
- Campos numericos aceitam espacos em volta (de qualquer tipo Unicode), sinal `+` ou `-` opcional e so digitos ASCII
  `0-9` (na calculadora, tambem `.` ou `,` decimal, e digitos hexadecimais no modo HEX16).

### Ferramentas > Calculadora analogica

Abre em janela propria, no formato da planilha original ("Escala de conversao entre a UTR e o SCADA"):

- `Transdutor e faixa`: `Transdutor` (`0-20 mA`, `4-20 mA` ou `outro`), `Faixa` (`Unipolar`: comeca em 0;
  `Bipolar`: sempre -20 a +20 mA num transdutor 0-20 mA; escolher Bipolar poe 0-20 mA, escolher 4-20 mA volta para
  Unipolar), `Limite inferior (mA)` e `Limite superior (mA)` (o transdutor preenche; digitar limites escolhe o
  transdutor: 4 e 20 = 4-20 mA, 0 e 20 = 0-20 mA, outros = `outro`), `Range inf (ENG)`, `Range sup (ENG)` (ENG = Unidades de Engenharia), `BIAS` e
  `SCALE`.
- `Ponto`: `Medido (ENG)`, `mA`, `INT16` e `HEX16`.
- Qualquer campo editado recalcula os outros na hora; o campo editado nunca e reescrito e nada e apagado. Entrada
  invalida so mostra o motivo na linha de status (ex.: `INT16 deve ser um inteiro entre -32768 e 32767.`) e nao
  muda nenhum outro campo. Mesma regra dos outros apps (referencia: app Web).
- `Range` -> `BIAS`/`SCALE`. Editar `BIAS` ou `SCALE` (copiados do banco) -> `Range`, so onde e unico e exato:
  4-20 mA `inf = (4 x BIAS + SCALE) / 5`, 0-20 mA `inf = BIAS`, bipolar `inf = 2 x BIAS - SCALE` (BIAS = valor em
  0 mA); `sup = SCALE`. Com transdutor `outro` nao ha resposta unica: aparece o aviso e a faixa nao muda.
- `INT16`/`HEX16` -> engenharia e unico (o valor que o SCADA mostra; no bipolar, INT16 negativo volta como x 20 /
  32768). Engenharia -> INT16 trunca, entao ida e volta difere em ate 1 contagem (coluna `SCADA` da tabela).
- `Tabela de 5 pontos (como a planilha)`: 0, 25, 50, 75 e 100% da faixa (bipolar simetrico: -max, -50%, BIAS, +50%,
  max), com mA, INT16, HEX16 e o valor que o SCADA mostra. Menu `Editar` copia linhas da tabela.
- Botao `Grafico`: ENG x INT16 (eixo Y `ENG`, eixo X `INT16 (mA)`, com o mA de cada ponto), a reta do SCADA desde o BIAS, os 5 pontos e o ponto
  atual; acompanha as alteracoes da calculadora.
- Formulas (as do SCADA NMR5): `eng = BIAS + (SCALE - BIAS) x INT16 / 32767`; `inclinacao = Limite superior x
  (Range sup - Range inf) / (Limite superior - Limite inferior)`, `BIAS = Range sup - inclinacao`, `SCALE = BIAS +
  inclinacao = Range sup` (o app usa o Range sup direto: somar BIAS + inclinacao perde precisao em faixas extremas,
  ex.: 4-20 mA, -1e16..0.1 -> SCALE 0.1). `INT16 = mA / Limite superior x 32767` truncado; no bipolar, corrente negativa usa 32768 (`ROUNDDOWN` da planilha), INT16 de
  -32768 a 32767. Ex.: 4-20 mA, 0..100 -> BIAS -25, SCALE 100; 4-20 mA, 0..80 -> 6553, 13106, 19660, 26213, 32767.
- Ate a 7.4.1 o SCALE mostrado era a inclinacao, errado sempre que BIAS != 0 (todo 4-20 mA, ex. 125 em vez de 100);
  BIAS, mA, INT16 e HEX16 ja estavam certos.
- Linha de status: corrente, % do range e % do raw. `FORA ESCALA` na frente quando a corrente sai dos limites ou o
  INT16 sai da faixa (0-32767 unipolar, -32768-32767 bipolar); INT16 e HEX16 mostram `--` quando nao cabem em 16 bits.

### Ferramentas > Limpar filtros/calculos

Limpa o conversor, apaga a pesquisa das tabelas abertas e volta a calculadora aberta aos valores iniciais.

### Tabelas

`Tabelas > Localizacao das UTRs` e `Tabelas > Cores dos cabos` (tambem pelos dois botoes da janela principal) e
`Tabelas > Canais e protocolos` (canal, canal alternativo, endereco no canal, protocolo, tipo do canal, baud, IP e
porta de cada UTR) abrem cada tabela em janela propria. Em todas:

- Ordenar: clique no cabecalho da coluna (numeros em ordem numerica, `127,6` inclusive).
- `Pesquisar`, acima da tabela: filtra as linhas pelo texto digitado, em todas as colunas, sem diferenciar
  maiusculas de minusculas nem acentos. Campo vazio mostra tudo.
- Copiar: clique direito (ou tecla de menu / Shift+F10) na tabela, ou o menu `Editar` da janela: `Copiar valor` (a
  celula), `Copiar linha` (valores separados por TAB: cola em colunas no Excel), `Copiar linha com cabecalho` e
  `Selecionar tudo` (Ctrl+A). Ctrl+C copia a celula com uma linha selecionada e as linhas com varias; Ctrl+Shift+C
  copia as linhas; duplo clique copia o valor da celula. TAB ou quebra de linha dentro de um valor vira espaco.
- Nenhuma coluna e cortada: cada coluna tem a largura do conteudo e do cabecalho; janela estreita rola para o lado. A
  janela nunca abre maior que a area util da tela (a tabela de UTRs rola em telas baixas).
- Cores de fios (documento Itaipu 6006-DC-7199-E R1): as linhas de grupo Laranja e Violeta (seta na celula `Par`,
  `> 37-40` fechado e `v 37-40` aberto na tela; cursor de mao) abrem e fecham os 9 fios do grupo com um clique, Enter
  ou Espaco. A pesquisa acha um grupo fechado pelo texto de um condutor (ex.: `Ciano` ou o fio `55`). A copia leva
  o dado sem enfeite: a linha de grupo sai sem `9 condutores` e sem a seta (ex.: `17-20`), a linha de um fio sem o
  recuo.
- A tabela de UTRs traz abaixo a observacao sobre UTR506 e UTR506-1 (IEC 60870-5-104). Canais e protocolos: fonte
  base SCADA NMR5 de 2026-07-14 (RANGER_SORTU + RANGER_SOPCP); tipo do canal como na base (PCI = serial, TCP = rede);
  baud so em canal serial, IP e porta so em canal TCP.

### Dados externos (CSV, opcional)

Arquivos `data/rtu_rows.csv` (UTRs), `data/cable_rows.csv` (cores) e `data/rtu_channel_rows.csv` (canais), com os
mesmos nomes e cabecalhos do app C++, substituem as linhas embutidas da tabela correspondente. Onde o app procura, na
ordem: `data\` na pasta do executavel, `..\data`, `..\share\nmr5-rtu\data` e `data\` da pasta atual. Na pratica:

- zip do Windows: `nmr5-rtu-bitbyte-java\data\`; instalado: `C:\Program Files\NMR5 RTU BitByte (Java)\data\` (criar
  essa pasta pede administrador); zip do Debian: `nmr5-rtu-bitbyte-java/data/`; `.deb`: `/opt/nmr5-rtu-bitbyte-java/data/`.
- Exe unico e `.run` nao leem esses arquivos (o app roda da pasta de cache): para usar CSV, use o zip ou o instalador.
- Cabecalhos exatos (primeira linha): `utr,som,logic,link,localizacao,unidade,cota,eixo` /
  `cor,pb,par,fio,anilha,corAnilha` / `utr,logic,canal,canal_alternativo,endereco,protocolo,tipo_canal,baud,ip,porta`.
- UTF-8 (com ou sem BOM, como o Excel grava em "CSV UTF-8"), separador virgula, aspas em valor com virgula (ex.:
  `"127,6"`). Em `cable_rows.csv`, as 9 primeiras linhas sao o padrao de cores usado para abrir os grupos.
- Arquivo com cabecalho errado, linha com numero de campos diferente ou sem linhas e ignorado sem aviso na tela: a
  tabela mostra os dados embutidos.

### Configuracoes > Tema

Gruvbox (padrao), Escuro, Claro, Cinza, Azul e Dracula, os mesmos nomes e cores dos apps Python e C++. Vale para todas
as janelas abertas. O tema escolhido fica gravado nas preferencias Java do usuario e volta na proxima execucao: no
Windows, chave `HKEY_CURRENT_USER\Software\JavaSoft\Prefs\nmr5-rtu-bitbyte-java` do registro; no Linux,
`~/.java/.userPrefs/nmr5-rtu-bitbyte-java/`. E a unica coisa que o app grava; desinstalar nao apaga essa chave.

### Ajuda > Guia NMR5

Abre o guia comum dos apps NMR5 (pontos analogicos BIAS/SCALE, pontos digitais SOSTAT pela Secao 21 do SDRM,
exemplos resolvidos e glossario, com figuras) em janela propria: nao bloqueia a janela principal, pode ser
minimizada, e abrir de novo traz a mesma janela para frente. O conteudo (`resources/guia/`) e gerado fora deste
repositorio, igual nos cinco apps; nao editar aqui.

### Ajuda > Sobre

Nome, versao, numero e data (UTC) do build (`build dev` fora do build oficial), funcao, autor, licenca, versao do Java e os
links do codigo no GitHub e no GitLab (clicaveis, abrem o navegador). O titulo da janela principal e curto:
`NMR5 RTU BitByte <versao> - Java`; menu Iniciar, instalador e pasta continuam `NMR5 RTU BitByte (Java)`.

## Versoes testadas

- Windows 11 Pro x64 (build 26300), tela 1920x1200 a 100%, usuario sem administrador, 2026-11-15:
  - exe unico (minimo e completo) e zip abertos de uma pasta com espaco e acento; conversor, calculadora, as tres
    tabelas (pesquisa, ordenacao, abrir grupos, copia), Configuracoes > Tema nos 6 temas e Sobre exercitados no
    executavel de release, com capturas;
  - instalador 7.4.0 (com administrador): instalado por cima do 7.3.0 (atualiza no lugar; Apps mostra 7.4.0), o app
    abre da pasta instalada e a desinstalacao remove pasta, atalho e entrada do registro.
- Java embutido: Eclipse Temurin 25.0.5+8. JAR: Temurin 25.0.5+8.
- Debian 13 amd64 (WSL): build oficial e testes automaticos; as telas nao foram exercitadas no Linux nesta rodada.

## Limitacoes conhecidas

- Exe unico e `.run`: nao leem o CSV externo (ver acima).
- Exe unico: as pastas de cache das versoes ate 7.3.0 em `%LOCALAPPDATA%\NMR5_RTU_cache` (nome
  `nmr5-rtu-bitbyte-java-7.x.x-...`) nao sao apagadas sozinhas; podem ser apagadas a mao com o app fechado.
- Instalador: pede administrador; sem esse direito, use o exe unico ou o zip. A 7.4.1 usa o mesmo script de
  instalador da 7.4.0, testado acima; o teste de atualizacao nao foi repetido com o instalador 7.4.1.
- Calculadora: o INT16 calculado e truncado (como nos apps Python e C++). Por isso o INT16 do limite inferior (ex.:
  6553 para 4 mA em 4-20 mA), digitado de volta como entrada INT16, da 3,99976 mA e aparece `FORA ESCALA`.
- Conversor: numero com mais de 10 digitos aparece como entrada invalida. A regra nao conhece as excecoes por UTR
  (ver "Alcance" acima): para elas so o banco responde.
- Copia: `Copiar valor` e `Copiar linha` levam o texto como esta na celula; na tabela de UTRs a cota leva os espacos
  de alinhamento (ex.: ` 108 `), e `Copiar linha com cabecalho` leva os espacos dos nomes das colunas.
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
| JUnit | 6.1.3 (BOM) | Testes | `build.gradle:22` | Trocar a versao do `junit-bom` |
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
| Cores de fios (cabos de UTR) | Documento Itaipu `6006-DC-7199-E R1`, "Tabla de correspondencia para diagramas de interconexiones - cables para TADMIC y SCADA", copia em `docs/6006-DC-7199-E_R1.pdf` | `CableTableSourceTest` fixa as linhas agrupadas do documento; em 2026-11-13 o fio do grupo II Laranja foi corrigido de 61-99 para 61-69 |
| Localizacao das UTRs | Configuracao do SCADA NMR5 (UTRs e seus canais/enlaces de comunicacao); nao ha documento publicado | Logic = `RTUNUM` e Link = `PHYADD` conferidos com a base NMR5 de 2026-07-14 nas UTRs IEC 60870-5-101; UTR506 e UTR506-1 usam IEC 60870-5-104 e mantem o Link historico, com observacao abaixo da tabela. SEMD1 e SEMD3 (66 linhas no total) so tem Logic e Link: os campos de localizacao nao existem na base e aparecem como `-` |
| Canais e protocolos das UTRs | Base SCADA NMR5 de 2026-07-14 (`docs/nmr5_db4_2026-07-14`: `RANGER_SORTU` + `RANGER_SOPCP`), gerada em `data/rtu_channel_rows.csv` por `uv run --no-project python tools/gen_rtu_channel_table.py data/rtu_channel_rows.csv` e copiada em `TableData.RTU_CHANNEL_DATA` | `RtuChannelTableTest` compara as 66 linhas do app com o CSV e fixa UTR501, UTR506, UTR506-1 e SEMD3 |

Ao alterar uma tabela, cite a fonte aqui e atualize o teste correspondente.

## Estrutura do Repositorio

```
NMR5_RTU_BitByte_Java/
|-- src/                          # 23 arquivos .java
|   |-- bitbyte/MyJFrame.java      # UI principal (Swing)
|   |-- bitbyte/AnalogCalculatorPanel.java  # Janela da calculadora analogica
|   |-- bitbyte/AnalogChartPanel.java  # Grafico da calculadora (engenharia x INT16)
|   |-- bitbyte/AppInfo.java       # Nome de exibicao, slug, versao e texto do Sobre
|   |-- operacoes/Calculos.java    # Logica de conversao
|   |-- operacoes/AnalogCalculator.java  # Calculo analogico (Raw Counts BIAS/SCALE)
|   |-- operacoes/NumberInput.java # Gramatica dos campos numericos
|   |-- rtu_location/              # Tabelas RTU, canais/protocolos e cores de cabos
|   `-- utils/                     # Listeners e utilitarios
|-- data/rtu_channel_rows.csv      # Canais e protocolos das UTRs (saida de tools/gen_rtu_channel_table.py)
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
| `nmr5-rtu-bitbyte-java-<versao>.jar` | JAR universal (multiplataforma, ~1,7 MB) |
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
| **v7.7.0** | **Gradle Wrapper** | **25** | **SCALE = Range sup direto (teste da faixa extrema), textos novos do alcance do SOSTAT, sem rodape com nome, Guia NMR5 revisado, grafico com eixo ENG** |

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
