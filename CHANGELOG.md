# Changelog

Formato: secoes por versao, mais recente primeiro. Versao: `gradle.properties`, chave `projVersion` (fonte unica).

## Nao lancado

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
- Tabela de cores de fios: as linhas de grupo Laranja e Violeta (pares 17-20 ... 37-40), com a seta em cima do numero (celula Par: `▸ 37-40` fechado, `▾ 37-40` aberto), "9 condutores" na primeira celula e cursor de mao, abrem os 9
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
