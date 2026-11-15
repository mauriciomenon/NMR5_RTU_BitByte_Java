# NMR5 RTU BitByte (Java) 7.3.0

Data: 2026-11-15

## Novidades

- Pesquisa em todas as tabelas (localizacao das UTRs, cores de fios, canais e protocolos): campo `Pesquisar` acima
  da tabela filtra as linhas pelo texto, em todas as colunas, sem diferenciar maiusculas nem acentos.
- Copia em todas as tabelas, pelo clique direito: `Copiar valor`, `Copiar linha` (valores separados por TAB, cola
  em colunas no Excel) e `Copiar linha com cabecalho`. Com varias linhas selecionadas, copia todas.
- Ctrl+C copia a celula selecionada; com varias linhas selecionadas, copia as linhas.
- Tabela de cores de fios: a linha de grupo e a linha de cada fio sao copiadas como aparecem na tela; o clique
  direito nao abre nem fecha o grupo.
- A janela principal, as conversoes BitByte/PTNO e a calculadora analogica nao mudaram.

## Artefatos

`<arch>` = `amd64` ou `arm64`. Os arquivos de cada plataforma existem quando foram gerados em um host daquele
sistema (atalho `build_<os>_<arch>`) e anexados ao release.

- Windows 11, arquivo unico: `nmr5-rtu-bitbyte-java-7.3.0-w11-<arch>-runtime-minimo.exe` ou `-runtime-completo.exe`.
- Windows 11, zip: `nmr5-rtu-bitbyte-java-7.3.0-w11-<arch>-runtime-minimo.zip` ou `-runtime-completo.zip`.
- Windows 11, instalador: `nmr5-rtu-bitbyte-java-7.3.0-w11-<arch>-installer.exe`.
- Debian 13: `nmr5-rtu-bitbyte-java-7.3.0-debian-<arch>.run`, `.zip` e `.deb`.
- macOS: `nmr5-rtu-bitbyte-java-7.3.0-macos-<arch>.dmg` e `.zip`.
- JAR universal (requer Java 25+): `nmr5-rtu-bitbyte-java-7.3.0.jar`.
- Checksums: `SHA256SUMS.txt`.

## Avisos

- Windows: os `.exe` nao tem assinatura de codigo; o SmartScreen pode pedir "Mais informacoes > Executar assim mesmo".
- macOS: sem assinatura Developer ID nem notarizacao: botao direito > Abrir na primeira vez.

Historico completo: `CHANGELOG.md`.
