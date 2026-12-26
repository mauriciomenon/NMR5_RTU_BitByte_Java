# Changelog

Formato: secoes por versao, mais recente primeiro. Versao: `gradle.properties`, chave `projVersion` (fonte unica).

## Nao lancado

## 8.0.1 - 2026-12-25

Correcoes de calculo da calculadora de Pontos Analogicos, as mesmas nas cinco versoes (Java, Python, C++, Rust e Web),
e defeitos de tela do Java.

### Corrigido
- INT16 saia 1 a menos em alguns valores (0-20 mA, maximo 0,94, ENG 0,94: 32766 em vez de 32767).
- O app recusava numero que ele mesmo escrevia com expoente (`8e-05`, `1e+06`, `-1.38778e-17`): os campos saem com ate
  10 algarismos, sem expoente, e a sobra de arredondamento vira 0. A tabela e o grafico tambem nao usam mais expoente.
- "Dentro da escala" aparecia com BIAS ou SCALE invalido na tela: o erro fica, sem tabela nem grafico, ate a escala
  valer.
- Editar o BIAS mudava o Valor de ENG maximo digitado (123456,7 virava 123457).
- Valor invalido (ENG `abc`) deixava o ponto anterior no grafico e na legenda.
- INT16 6553 em 4-20 mA (a contagem de ENG no minimo) dizia "Fora da escala".
- Copiar com o campo ou a celula vazia apagava a area de transferencia.
- A celula selecionada na tabela da calculadora apontava para outro ponto quando a linha "Atual" entrava ou saia.
- Tela pequena (ex.: 1920x1080 a 150%): a janela principal e a do guia abriam maiores que a tela. Agora abrem na area
  util, e as abas Pontos Analogicos e Pontos Digitais rolam com a roda do mouse.
- Linux e FreeBSD: os rotulos "Valor de ENG minimo" e "maximo" saiam cortados com fontes mais largas.
- FreeBSD sem X11: mensagem curta no terminal, como no Linux, em vez da pilha de erro do Java.

### Mudou
- Valores aceitos de -1000000000 a 1000000000; fora disso, "Valor de ENG maximo fora de -1000000000 a 1000000000."
- Navegador que nao abre, guia que nao pode ser gravado e area de transferencia ocupada mostram um aviso na tela (antes
  so o log registrava).

## 8.0.0 - 2026-12-25

Interface e estrutura do app Rust 2.0.0: mesma tela, mesmos textos (com acentos), mesmos dados e mesmos testes de
referencia dos cinco apps NMR5.

### Mudou
- Uma janela com cinco abas: Pontos Analogicos, Pontos Digitais, Localizacao das UTRs, Canais e Protocolos e Cabos
  (antes conversor na janela principal e calculadora, tabelas e grafico em janelas separadas). Menus Arquivo,
  Editar, Exibir, Configuracoes e Ajuda com os atalhos do Rust (Ctrl+1 a Ctrl+5, Ctrl+G, F1, Ctrl+C,
  Ctrl+Shift+C, Ctrl+A, Ctrl+Q); separador antes de "Grafico da escala" e de "Copiar IP e porta".
- Visual do Rust com o proprio Swing (antes Nimbus), sem biblioteca nova: Metal sem gradientes nem bordas 3D, com
  botoes, abas, menus e bordas de campo desenhados no app; fonte Segoe UI 14 px, medidas do Rust (linhas de tabela de
  32 px, botoes e campos de 33 px, conteudo de no maximo 1240 px centralizado).
- Pontos Analogicos: transdutor 0-20/4-20 mA, Unipolar/Bipolar, oito campos (Valor de ENG minimo/maximo, BIAS,
  SCALE, Valor de ENG, Corrente, INT16, HEX16), "Dentro da escala"/"Fora da escala (...)", grafico pequeno ao lado
  dos campos e tabela de 5 pontos com a linha "Atual". Sairam o transdutor "outro", os limites em mA e o "Medido".
- Grafico da escala em janela propria que acompanha a aba; o ponto vermelho se arrasta com o mouse, contagem a
  contagem.
- Pontos Digitais: uma linha por sentido (BITBYTE -> PNTNO e PNTNO -> BITBYTE) com Converter; a unica mensagem e
  "Entrada invalida."; tabela "Faixas definidas" com S_F, equacoes alinhadas e d em italico; bloco Referencia.
- Tabelas: colunas espacadas pelo centro (regra dos cinco apps), sem barra de rolagem visivel, sem coluna de numero
  da linha. Busca so em Localizacao das UTRs, com "Ir" que marca as celulas pela cor do texto. Copia como no Rust
  (Copiar valor, Copiar linha, Copiar tabela, Copiar cabecalho, Copiar IP e porta); duplo clique copia a celula.
- Temas: os 7 do Rust (Gruvbox, Escuro, Claro, Cinza, Azul, Dracula e Rust, o padrao) e o quadradinho a direita das
  abas; a escolha fica nas preferencias Java com a chave do Rust (um tema 7.x gravado volta como Rust).
- Sobre em janela propria (600 x 412, OK, Enter ou Esc): "Versao 8.0.0 - commit <hash> - <data>" no build oficial,
  "dev" fora dele.
- Guia NMR5 da fonte comum (com acentos, sem nome nem data do banco) e Ajuda > Guia no navegador, que grava a copia
  web em `%LOCALAPPDATA%\NMR5\guia` e abre no navegador.
- Dados num CSV embutido no jar (`resources/data/*.csv`, os mesmos do Rust e do Python); saiu a leitura de CSV
  externo. `docs/nmr5_db4_2026-07-14` passou a `docs/banco_scada`.
- Erros sem console: excecoes nao tratadas e avisos do Swing vao para
  `%LOCALAPPDATA%\NMR5\nmr5-rtu-bitbyte-java-erro.log`; o app segue, salvo falta de memoria, invariante quebrada ou
  falha antes da janela principal.
- O Java 8 (Bitbyte/, build.xml, nbproject/, jars JDK 8 e XMLs do Launch4j) foi para `legado_java8/`, sem mudanca.
- Icone novo ("SCADA" sobre "NMR5"; em 16-24 px so "NMR5") no exe, no exe unico, no instalador, no menu do Linux,
  no .app do macOS e nas janelas (antes as janelas mostravam o icone padrao do Java).

### Corrigido
- Editar > Copiar e Editar > Selecionar tudo, pelo menu, valem para o campo de texto com o foco (o menu aberto tirava
  o foco e copiava a tabela).
- Tab e Shift+Tab saem das tabelas.
- Janela estreita: as notas a direita quebram em mais linhas em vez de terminar em "...".
- Valor de ENG maximo com mais de 300 algarismos: a celula sem numero mostra "--" (dava erro no log a cada tecla).
- Busca com espaco nao separavel colado encontra a UTR.

## 7.7.0 - 2026-11-18

Rodada 3 dos cinco apps NMR5: mesmos textos, mesmo calculo e mesmos vetores de teste.

### Corrigido
- SCALE agora e o Range sup direto (corrige perda de precisao com faixas extremas). O Java ja calculava assim; teste
  novo igual nos cinco apps: 4-20 mA, Range inf -10000000000000000, Range sup 0.1 -> SCALE 0.1 exato (tambem no
  bipolar). 0..100 continua BIAS -25, SCALE 100.
- Calculadora: a coluna SCADA da tabela de 5 pontos cortava valores longos (4-20 mA, 0..100: `-0.001525...`); as
  colunas agora tem a largura dos valores.

### Mudou
- Textos do SOSTAT: nota "Regra do SDRM Secao 21. Para um ponto especifico, o banco e a referencia." (antes:
  "Regra do SDRM Secao 21, valida para as UTRs padrao."); `?` com "Excecoes: SEMD1, SEMD3, SEMD4, CAG60, UTRCLP,
  UTRs pseudo e 4WAY de CD01, ECCANDE e 765kV. Ha pontos divergentes tambem em UTRs padrao (ex.: UTR670-1).";
  PNTNO 0-2047 (`PNTNO -> BITBYT`): "Resultado: Bloco 2WAY sem timestamp (Secao 21). Se for analogico (SOANLG):
  BITBYT = PNTNO."
- Saiu o rodape "Sugestoes/erros: Menon" da janela principal: nenhum nome na tela principal.
- Guia NMR5 revisado (texto formal) e figuras novas, com as versoes @2x.
- Grafico da calculadora: titulo "ENG x INT16", eixo Y com o nome `ENG`, janela menor (640 x 420, antes 720 x 460).
- Linux sem X11 (sem DISPLAY, servidor X que nao responde ou biblioteca X11 faltando): em vez do erro do Java, o
  app escreve no terminal "X11 indisponivel.", o que falta, o comando de instalacao da distribuicao (apt, dnf,
  pacman ou zypper; XWayland numa sessao Wayland) e o link da secao "Linux: X11 e Wayland" do README; sai com
  codigo 2. O Java (Swing) nao tem Wayland: nao ha modo de reserva.
- Tabelas: numeros alinhados a direita (cabecalho tambem), faixas e codigos (0-2047, 0x4ccc) no centro, texto a
  esquerda. Seta da mensagem da calculadora: "BIAS/SCALE &#8594; Range" usa a seta Unicode (antes "->").

## 7.6.0 - 2026-11-17

Correcao do conversor digital (SOSTAT); mesma regra, mesmos textos e mesmos vetores de teste nos cinco apps NMR5
(referencia: app Web 0.3.0).

### Corrigido
- Conversor digital (SOSTAT): os blocos de 2 bits do SDRM Secao 21.4 estavam incompletos. O app so conhecia
  25000-25063, 36000-36063 e 36088-36095; o resto dos blocos dava "Entrada invalida". Agora valem os quatro
  blocos inteiros, nos dois sentidos: 20000-20255 <-> 4096-4599, 25000-25255 <-> 4608-5111,
  33000-33255 <-> 5120-5623 e 36000-36255 <-> 5632-6135. Pontos que existem no banco e davam erro:
  36086/5798, 36087/5799 (UTR509A e UTR618A), 25133/4869 e 25143/4887 (ECCANDE).
- Nenhum numero que a versao anterior ja dava mudou (conferido de -5 a 70000 nos dois sentidos, teste
  `SostatRuleTest`); 888 entradas em cada sentido passaram de erro para numero.
- Cabos: um `cable_rows.csv` externo sem as 9 linhas de cores no inicio (ex.: so uma linha de grupo) era aceito e a
  pesquisa ou abrir o grupo dava erro (IndexOutOfBounds); um grupo com faixas que nao cobrem 4 pares e 9 fios (ex.:
  17-18, 51-52) abria em linhas fora das faixas. Os dois arquivos agora sao recusados e o app usa a tabela embutida.
- Cabos: abrir um grupo achado pela pesquisa (ex.: `55`) escondia a linha do grupo e com ela o controle de fechar;
  a linha do grupo continua na tela acima dos condutores.
- Calculadora: valor extremo (ex.: 4-20 mA, 0..10, medido 1e8) saturava a contagem em 2147483647 e dava `% raw` e
  valor do SCADA errados; a contagem truncada agora guarda o tamanho real, como no app Python.

### Mudou
- Nomes alinhados ao banco e ao SDRM: o antigo campo PTNO e o BITBYT; o antigo BitByte e o PNTNO.
- Conversor com um campo so (`BITBYT (endereco IEC) ou PNTNO (ponto NM)`), botoes `BITBYT -> PNTNO` (Enter) e
  `PNTNO -> BITBYT`, resultado com rotulo (`PNTNO do BITBYT 36086`) e mensagens curtas: `Erro`, `Resultado` ou
  `Aviso` (pseudo ponto: "Faixa de pseudo ponto: BITBYT 0 nas UTRs padrao. SEMD1, SEMD3 e SEMD4 tem pontos reais
  aqui."). Sairam "Valor fora das faixas conhecidas...", "Por favor, preencha o campo...", "SOSTAT", "2WAY sem
  timestamp" e "PseudoPoint retorna PTNO 0".
- Nota de uma linha "Regra do SDRM Secao 21, valida para as UTRs padrao." com um `?` que mostra as UTRs onde a regra
  nao vale ("Excecoes: SEMD1, SEMD3, SEMD4, CAG60, UTRCLP e UTRs pseudo. 4WAY de CD01, ECCANDE e 765kV: numeracao
  propria."); o texto completo esta no README. Saiu o titulo "IEC-870-5 SDRM".
- Tabela `Faixas aceitas pelo conversor` na janela principal (os quatro blocos inteiros; "LATCH" virou "LACH", o
  nome do SDRM e do banco).
- Sem dicas de uso na tela (a explicacao esta no README): sairam "Qualquer campo recalcula os outros; BIAS/SCALE ->
  faixa so com 0-20 ou 4-20 mA." (calculadora), "Grupos Laranja e Violeta: clique na linha..." (cabos) e a nota de
  fonte e tipos de canal (canais e protocolos).
- Licenca: GPL v2 ou posterior (antes: sem licenca). `LICENSE` na raiz, no JAR, nos zips, no exe unico, no
  instalador e nos pacotes Debian (`/usr/share/doc/nmr5-rtu-bitbyte-java/copyright`, so a linha da licenca); linha
  no Sobre. O campo "Copyright" das propriedades dos exe diz `GPL-2.0-or-later` (antes: `Copyright (C) 2026`).
- `Ajuda > Guia NMR5`: o guia comum dos apps NMR5 (analogicos BIAS/SCALE, digitais SOSTAT e exemplos, com figuras)
  em janela propria, nao modal; abrir de novo traz a mesma janela para frente.
- Nota da tabela de UTRs: "Obs.: UTR506 e UTR506-1 utilizam o protocolo IEC 60870-5-104 (TCP); os valores de Link
  mantidos sao os do enlace anterior." Calculadora: `eng` virou `ENG` (dica "Unidades de Engenharia").
- Janela principal maior ou maximizada: os paineis crescem junto ate 1150 px de largura e o conteudo fica no centro
  (antes: coluna estreita encostada num canto). Rodape `Sugestoes/erros` na fonte normal do app (antes, menor).
- O `?` da nota de alcance e um quadrado da altura da linha do texto, na fonte normal.
- Os botoes `Localizacao das UTRs` e `Cores dos cabos` da janela principal sao a mesma acao dos itens do menu
  `Tabelas` (mesmo nome; o botao dos cabos chamava `Codigo e Cores dos Cabos de UTRs`).
- O README traz a fonte e os tipos de canal da tabela `Canais e protocolos` (antes numa nota embaixo da tabela).
- Flags de teste `--bitbyt <n>`, `--pntno <n>`, `--scope-tip` e `--guide`, para capturas do executavel sem mouse
  ou teclado.

## 7.5.0 - 2026-11-17

Calculadora analogica v2, no formato da planilha original "Escala de conversao entre a UTR e o SCADA".

### Novo
- Transdutor `0-20 mA` / `4-20 mA` / `outro` (limites digitados) e faixa `Unipolar` (comeca em 0) / `Bipolar`
  (sempre -20 a +20 mA num transdutor 0-20 mA; escolher Bipolar poe 0-20 mA, escolher 4-20 mA volta para
  Unipolar). No bipolar o INT16 vai de -32768 a 32767: corrente negativa conta sobre 32768
  (`ROUNDDOWN(mA / 20 x 32768)`), positiva sobre 32767 (`INT(mA / 20 x 32767)`), como na planilha; INT16 negativo
  volta como x 20 / 32768; BIAS = valor em 0 mA. Bipolar com limites nao simetricos e erro.
- Caminho inverso so onde e unico e exato: `BIAS` e `SCALE` (copiados do banco) dao a faixa para o transdutor
  escolhido (4-20 mA: inf = (4 x BIAS + SCALE) / 5; 0-20 mA: inf = BIAS; bipolar: inf = 2 x BIAS - SCALE; sup =
  SCALE); com transdutor `outro` nao ha inverso (aviso, faixa nao muda). INT16/HEX16 -> engenharia mostra o valor do
  SCADA; engenharia -> INT16 trunca (ate 1 contagem de diferenca na volta). BitByte -> PTNO continua sem inventar
  resposta onde ela nao e unica (pseudo 7000-8192 e posicoes vazias seguem com aviso/erro).
- Qualquer campo (limites, faixa, BIAS, SCALE, medido, mA, INT16, HEX16) recalcula os outros enquanto se digita; o
  campo editado nunca e reescrito e nada e apagado; entrada invalida so mostra o motivo e nao muda nenhum outro
  campo. Mesma regra e mesmos vetores de teste do app Web 0.2.0. Saem o botao `Calcular`, o seletor `Entrada` e os
  botoes de preset (agora o transdutor).
- Tabela de 5 pontos sempre visivel (0, 25, 50, 75, 100% da faixa; bipolar: -max, -50%, BIAS, +50%, max) com mA,
  INT16, HEX16 e o valor que o SCADA mostra; menu `Editar` copia as linhas.
- Botao `Grafico`: engenharia x INT16 (com mA), reta do SCADA desde o BIAS, os 5 pontos e o ponto atual, nas cores do
  tema; acompanha a calculadora.
- Titulo da janela curto, igual nos quatro apps: `NMR5 RTU BitByte 7.5.0 - Java` (menu Iniciar, instalador e pasta
  continuam `NMR5 RTU BitByte (Java)`).
- `Ajuda > Sobre` com visual novo e links clicaveis do codigo no GitHub e no GitLab.
- Flag de teste `--calc "<0-20|4-20>;<Unipolar|Bipolar>;<range inf>;<range sup>;<medido>"` e `--chart` para capturas.

## 7.4.2 - 2026-11-16

Correcao grave da calculadora analogica.

### Corrigido
- SCALE errado desde a 7.2.0: SCALE estava errado sempre que BIAS != 0, ex. todo 4-20 mA. A calculadora mostrava
  como SCALE a inclinacao (`Limite superior x span do range / span de corrente`), mas o SCADA NMR5 usa
  `eng = BIAS + (SCALE - BIAS) x INT16 / 32767`: SCALE e o valor de engenharia em INT16 32767 (`BIAS + inclinacao`,
  igual ao `Range sup`). Ex.: 4-20 mA, 0..100 mostrava BIAS -25 e SCALE 125; o certo (planilha original e banco DB4,
  `RANGER_SOANLG`) e BIAS -25, SCALE 100. 4-20 mA 0..80: SCALE 100 -> 80; 0-20 mA -36..36: SCALE 72 -> 36. Os casos
  com BIAS = 0 (0-20 mA a partir de 0, bipolar simetrico) ja estavam certos. BIAS, mA, INT16, HEX16 e o valor medido
  nao mudam. Quem copiou SCALE da calculadora para o banco deve conferir esses pontos.
- Testes com os vetores da planilha e do banco (`AnalogCalculatorTest`) e README com a formula do SCADA.
- Flag de teste `--calc "<lim inf>;<lim sup>;<range inf>;<range sup>;<medido>"` (como `--table`): abre a
  calculadora ja calculada, para capturar a tela do release sem mouse nem teclado.

## 7.4.1 - 2026-11-15

Correcao da 7.4.0 (revisao final antes de repassar o programa).

### Corrigido
- Linha selecionada das tabelas (e da lista do campo `Entrada` da calculadora) ilegivel nos 6 temas: o Nimbus
  escrevia o texto selecionado na cor do fundo dos campos (escuro sobre a selecao escura no Gruvbox, Escuro e
  Dracula; quase branco sobre a selecao clara no Claro, Cinza e Azul; contraste 1,2 a 1,9). Agora usa a cor de texto
  selecionado de cada tema (a mesma do app C++), com contraste de 5,5 a 8,3. Teste: `ThemesTest`.
- Janela de tabela maior que a tela: a de UTRs abria com ~1200 px de altura e, numa tela 1080p, a observacao do
  rodape e as ultimas linhas ficavam atras da barra de tarefas. A janela agora abre no canto da area util e no
  maximo do tamanho dela; a tabela rola.

### Documentacao
- README reescrito para quem recebe o programa: qual arquivo baixar, requisitos, uso de cada tela e menu (faixas do
  conversor, formulas da calculadora, pesquisa, copia, CSV externo e onde colocar, tema), versoes testadas e
  limitacoes conhecidas. Removidos o link quebrado do `-latest.jar`, a frase "o app nao grava configuracao" (grava o
  tema) e os pacotes que o release nao traz.
- Arquivos versionados de novo so em ASCII (setas da tabela de cores no README, CHANGELOG, notas da 7.2.0 e teste).

## 7.4.0 - 2026-11-15

Paridade com os apps Python e C++ (rodada 2). A janela principal e as janelas antigas continuam iguais; o novo
entra pelos menus.

### Adicionado
- Menu `Configuracoes > Tema` com os 6 temas dos tres apps: Gruvbox (padrao), Escuro, Claro, Cinza, Azul,
  Dracula, com as cores do app C++. O tema escolhido fica gravado (Java Preferences do usuario) e volta na
  proxima execucao. Os temas sao aplicados sobre o Nimbus, em todas as janelas abertas.
- `Ajuda > Sobre` com numero e data do build: `Versao 7.4.0 - build <N> (<AAAA-MM-DD>)`. N =
  `git rev-list --count HEAD` e a data (UTC) do build, gravados no manifest do JAR so pelos atalhos oficiais
  (`build_<os>_<arch>`); fora deles aparece `build dev`. Frase de funcao curta, em uma linha.
- `Ferramentas > Limpar filtros/calculos`: limpa o conversor, a pesquisa das tabelas abertas e volta a calculadora
  aberta aos valores iniciais.
- `Tabelas > Localizacao das UTRs` e `Tabelas > Cores dos cabos` (as mesmas janelas dos botoes).
- Menu `Editar` em cada janela de tabela (`Copiar valor`, `Copiar linha`, `Copiar linha com cabecalho`,
  `Selecionar tudo`); `Selecionar tudo` tambem no clique direito. Ctrl+Shift+C copia as linhas; duplo clique copia
  o valor da celula.
- Conversor: aviso na linha de status para resultado valido em faixa especial, com o texto do app C++: `SOSTAT`
  (PTNO 0-2047), `2WAY sem timestamp` (BitByte 0-2047), `PseudoPoint retorna PTNO 0` (BitByte 7000-8192).
- CSV externo que substitui os dados embutidos, com os nomes, cabecalhos e pastas do app C++:
  `data/rtu_rows.csv`, `data/cable_rows.csv`, `data/rtu_channel_rows.csv` ao lado do executavel (ou `../data`,
  `../share/nmr5-rtu/data`, `data/` da pasta atual). Arquivo invalido e ignorado.

### Alterado
- Tabela de cores de fios: a copia leva o dado sem enfeite (sem `9 condutores`, sem a seta, sem o recuo do fio),
  como nos apps Python e C++; a pesquisa acha um grupo fechado pelo texto de um condutor (ex.: `Ciano`, fio `55`).
- Colunas: largura do conteudo e do cabecalho com a seta de ordenacao, medida com o renderizador do Nimbus;
  janela estreita rola para o lado em vez de cortar coluna; a janela abre larga o bastante para todas as colunas.
- Exe unico (`tools/sfx/sfx_launcher.cpp`, igual nos tres repos): a limpeza apaga `<cache>\<prefixo>*`
  (prefixo = id sem `-<versao>-<sha12>`) e os caches com nomes antigos (`nmr5-rtu-*`, `BitByte-*`) fora de uso.
  O id do Java passou a `nmr5-rtu-bitbyte-java-<variante>-<versao>`: runtime minimo e completo nao apagam mais o
  cache um do outro.
- Raiz do repo so com os atalhos `build_<os>_<arch>` e `clean`: `bitbyte.ps1`/`bitbyte.sh` (rodar o JAR em
  desenvolvimento) foram para `scripts/variants/`.

### Interno
- Opcoes so para teste (captura sem mouse nem teclado): `--theme <Nome>` (nao grava), `--menu configuracoes`,
  `--about`.

## 7.3.0 - 2026-11-15

Vale para as tres tabelas: localizacao das UTRs, cores de fios e canais e protocolos.

### Adicionado
- Campo `Pesquisar` acima de cada tabela: filtra as linhas pelo texto digitado, procurando em todas as colunas,
  sem diferenciar maiusculas de minusculas nem acentos. Apagar o texto mostra todas as linhas de novo. A ordenacao
  pelas colunas continua funcionando com o filtro ativo.
- Menu de contexto (clique direito, tecla de menu ou Shift+F10) em cada tabela, com `Copiar valor` (celula sob o
  mouse), `Copiar linha` (linha inteira, valores separados por TAB: cola em colunas no Excel) e `Copiar linha com
  cabecalho` (os nomes das colunas na primeira linha). Com varias linhas selecionadas, copia todas, na ordem em
  que aparecem. TAB ou quebra de linha dentro de um valor vira espaco.
- Tabela de cores de fios: a linha e copiada como aparece. A linha de grupo sai com `9 condutores` e a seta do
  par; a linha de um fio aberto sai com a cor, o par e o fio daquele condutor. A pesquisa tambem usa o que a linha
  mostra e so encontra os fios de um grupo que esteja aberto.

### Alterado
- Ctrl+C nas tabelas: com uma linha selecionada copia so a celula selecionada (antes copiava a linha inteira); com
  varias linhas selecionadas continua copiando as linhas, separadas por TAB.
- Tabela de cores de fios: o clique direito em uma linha de grupo abre o menu de copia e nao abre nem fecha o
  grupo.

### Interno
- Opcoes de linha de comando so para teste (captura de tela sem mouse nem teclado), sem uso para o usuario:
  `--table utr|cabos|canais`, `--search <texto>` e `--show-copy-menu`.

## 7.2.0 - 2026-11-15

A janela principal nao mudou; as novidades abrem pelo menu ou dentro das tabelas. As mesmas regras valem nos apps
Python e C++.

### Adicionado
- Menu `Ferramentas > Calculadora analogica`: janela nova com a calculadora de pontos analogicos (Raw Counts
  BIAS/SCALE). Entrada em valor medido, mA, INT16 ou HEX16; mostra medido, mA, BIAS, SCALE, INT16 e HEX16, avisa
  `FORA ESCALA` e mostra `--` no INT16/HEX16 quando a contagem nao cabe em 16 bits. Mesmos calculos, limites e
  mensagens dos apps Python e C++ (testes portados). Botoes `0-20 mA` e `4-20 mA` preenchem os valores tipicos.
- Calculadora analogica: span de range, limite superior ou span de corrente com modulo ate 1e-12 e tratado como zero
  e recusado (`Range superior deve ser diferente do inferior`, `Limite superior deve ser diferente de zero`,
  `Limites de corrente invalidos`), como no app C++.
- Menu `Tabelas > Canais e protocolos`: janela nova com a tabela "Canais e protocolos das UTRs" (66 linhas: UTR,
  Logic, canal, canal alternativo, endereco no canal, protocolo, tipo do canal, baud, IP, porta) e a fonte abaixo
  dela. Dados da base SCADA NMR5 de 2026-07-14 em `data/rtu_channel_rows.csv`, gerados por
  `tools/gen_rtu_channel_table.py`.
- Tabela de localizacao das UTRs: linhas SEMD1 (Logic 102, Link 68) e SEMD3 (Logic 105, Link 72), 66 linhas no
  total; os campos de localizacao nao existem na base e aparecem como `-`.
- Tabela de cores de fios: as linhas de grupo Laranja e Violeta (pares 17-20 ... 37-40), com a seta em cima do numero (celula Par: `> 37-40` fechado, `v 37-40` aberto (triangulos na tela)), "9 condutores" na primeira celula e cursor de mao, abrem os 9
  fios do grupo logo abaixo com um clique, Enter ou Espaco, e fecham do mesmo jeito. As 54 linhas seguem o
  documento 6006-DC-7199-E R1 (mesmas cores do grupo Rosa, pares e fios do grupo) e sao geradas a partir da linha
  do grupo. Com uma coluna ordenada (crescente ou decrescente) os fios continuam logo abaixo do seu grupo.

### Alterado
- Campos numericos (PTNO, BitByte e os da calculadora): aceitam espacos em volta de qualquer tipo Unicode (tab,
  U+00A0, U+2007, U+202F, U+3000), sinal `+` ou `-` opcional e so digitos ASCII `0-9`. Digitos de outros alfabetos
  (largura total, arabico-indico, devanagari), que antes eram aceitos em PTNO e BitByte, agora dao a mensagem de
  campo invalido; espacos no meio, `_`, letras e sinal duplo continuam recusados.
- Tela Sobre cita o calculo analogico.

## 7.1.0 - 2026-11-14

Nota de atualizacao: o app passa a se chamar `NMR5 RTU BitByte (Java)` e todo binario, pacote e arquivo de release
comeca com `nmr5-rtu-bitbyte-java`. As instalacoes antigas sao substituidas: o instalador do Windows desinstala
sozinho o "BitByte" anterior (chave `BitByte`) e o `.deb` `nmr5-rtu-bitbyte-java` remove os pacotes `bibyte` e
`bitbyte`. O app nao grava configuracao nem dados do usuario (nao usa `Preferences` nem pasta em `user.home`),
entao nada precisa ser migrado. As conversoes BitByte/PTNO e as tabelas nao mudaram.

### Corrigido
- Os nomes nao diziam a linguagem e as tres implementacoes (Java, Python, C++) nao se distinguiam nos pacotes;
  agora o comando e `/usr/bin/nmr5-rtu-bitbyte-java` e as tres podem ficar instaladas juntas.
- O atalho de build deixava `build/` e `.gradle/` na arvore; agora apaga os temporarios tambem ao terminar
  (sobram so `dist/` e `.tools/`; `build/release/` continua preservada).

### Adicionado
- Tela Ajuda > Sobre: nome, versao, funcao do app, Java em uso (versao e fornecedor lidos na execucao) + Swing,
  autor e link do codigo.
- Titulo da janela `NMR5 RTU BitByte (Java) <versao>` (versao lida do manifesto do JAR, `Implementation-Version`).
- `.deb`: comando `/usr/bin/nmr5-rtu-bitbyte-java`, atalho de menu
  (`/usr/share/applications/nmr5-rtu-bitbyte-java.desktop`) com icone, e-mail do mantenedor e
  `Conflicts`/`Replaces`/`Provides: bibyte, bitbyte`.
- `.run` do Debian: confere a pasta extraida contra um manifesto (`.nmr5-manifest`) a cada execucao e extrai de
  novo se faltar ou mudar algum arquivo; apaga as extracoes antigas do mesmo app que nao estao abertas.
- Instalador do Windows: desinstala a instalacao antiga (chave `BitByte`) antes de instalar; grava o editor.
- Teste que fixa nome de exibicao, slug e versao entre `AppInfo`, `distribution.gradle`, `settings.gradle`,
  o instalador, o script do `.deb`, o README e este arquivo.
- `CHANGELOG.md`.

### Alterado
- Nomes dos produtos: `BitByte-<versao>-...` virou `nmr5-rtu-bitbyte-java-<versao>-<os>-<arch>...`
  (Windows continua com `-runtime-minimo` e `-runtime-completo`); JAR `nmr5-rtu-bitbyte-java-<versao>.jar`.
- Executavel e pasta do app: `BitByte\BitByte.exe` virou `nmr5-rtu-bitbyte-java\nmr5-rtu-bitbyte-java.exe`
  (Linux: `nmr5-rtu-bitbyte-java/bin/nmr5-rtu-bitbyte-java`).
- Windows: instala em `C:\Program Files\NMR5 RTU BitByte (Java)\`, atalho `NMR5 RTU BitByte (Java)`, chave de
  desinstalacao `nmr5-rtu-bitbyte-java`. Cache do exe unico:
  `NMR5_RTU_cache\nmr5-rtu-bitbyte-java-<versao>-<variante>-<hash>`.
- `.deb`: pacote `nmr5-rtu-bitbyte-java` em `/opt/nmr5-rtu-bitbyte-java/` (antes `bibyte` em `/opt/bibyte/`).
- macOS: o app e `nmr5-rtu-bitbyte-java.app`.
- Tarefas Gradle antigas (`packageWinExe`, `packageWinMsi`, `packageDeb`, `packageMacDmg`, `prepareRelease`) e os
  workflows manuais usam os mesmos nomes novos (`nmr5-rtu-bitbyte-java-latest.jar`).
- Repositorio no GitHub: `mauriciomenon/NMR5_RTU_BitByte_Java`.

### Removido
- `release/UPLOAD-CHECKLIST.md` (desatualizado; o passo a passo esta em `RELEASE-DISTRIBUTION.md`).
- Nome `BitByte` dos produtos (fica so na migracao do instalador; `bibyte`/`bitbyte` so nas linhas de
  substituicao do `.deb`).

## 7.0.5 - 2026-11-13

### Corrigido
- Tabela "Cores de Fios": grupo II Laranja (pares 21-24) e fio 61-69, nao 61-99, conforme o documento Itaipu
  6006-DC-7199-E R1 (copia em `docs/6006-DC-7199-E_R1.pdf`; um teste fixa as faixas do documento).

### Alterado
- Build reproduzivel: `tools/versions.env` fixa o Temurin JDK 25.0.5+8 (URL e SHA-256 por plataforma) e o Gradle;
  os atalhos `build_<os>_<arch>` baixam e conferem o JDK em `.tools/` e ignoram JDKs do sistema.
- Runtime do pacote Debian passa a ser o Temurin (antes o OpenJDK do Debian). CI com runners `ubuntu-26.04`.

## 7.0.4 - 2026-11-13

### Corrigido
- Tabelas de UTR e de cores de fios: colunas numericas ordenam como numero (1, 2, 10), texto depois.
- Numero valido fora das faixas conhecidas (ou endereco invalido para ponto duplo) mostra "Valor fora das faixas
  conhecidas ou endereco invalido" em vez de pedir "um numero valido".
- O rotulo de erro nao corta mais o layout na primeira mensagem.
- Workflow de release: anexa o `.deb`, usa a tag correta em execucao manual, permissoes minimas e actions
  fixadas por SHA; `gradlew` com permissao de execucao.

### Adicionado
- Windows: executavel unico (`runtime-minimo` ~33 MB e `runtime-completo` ~46 MB), sem Java instalado.
- Debian: `.run` de arquivo unico, `.zip` e `.deb` com runtime minimo (~33 MB; antes ~170 MB).
- Atalhos na raiz por SO/arquitetura (`build_w11_amd64.ps1`, `build_debian_amd64.sh`, ...).

### Alterado
- `prepareRelease` nao apaga produtos ja gerados e nao exige WiX. JUnit 6.1.3.

## 7.0.3 - 2026-11-13

### Adicionado
- Variante Windows com runtime minimo (jlink: `java.base`, `java.desktop`, `java.logging`).
- CI: validacao Java e secret scan.

### Alterado
- Restaurados os JARs legados em `release/compilacao/`. Sem mudanca de logica em relacao a 7.0.2.

## 7.0.2 - 2026-06-17

### Adicionado
- Gradle Wrapper (`./gradlew build`, sem Gradle instalado).
- App-image Windows auto-contido via `jpackage --type app-image` (sem WiX).
- Launchers `bitbyte.sh` (Linux/macOS/WSLg) e `bitbyte.ps1` (Windows); ajuste de cursor WSLg/XWayland.

### Alterado
- Build organizado por SO e arquitetura (`build/native/<os>/<arch>/`, `build/release/<versao>/<os>-<arch>/`).
- Scripts shell sempre em LF (`.gitattributes`). CI passa a usar o Gradle Wrapper.

Versoes anteriores (v1.0.0 a v7.0.0): tabela "Historico de Versoes" do README.md.
