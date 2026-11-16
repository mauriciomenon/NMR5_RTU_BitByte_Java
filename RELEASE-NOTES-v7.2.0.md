# NMR5 RTU BitByte (Java) 7.2.0

Data: 2026-11-15

## Novidades

- Calculadora analogica (Raw Counts BIAS/SCALE) em janela propria: menu `Ferramentas > Calculadora analogica`.
  Entrada em valor medido, mA, INT16 ou HEX16; mesmos calculos e mensagens dos apps Python e C++.
- Tabela "Canais e protocolos das UTRs" em janela propria: menu `Tabelas > Canais e protocolos` (canal, canal
  alternativo, endereco no canal, protocolo, tipo do canal, baud, IP e porta; base SCADA NMR5 de 2026-07-14).
- Tabela de localizacao das UTRs: SEMD1 e SEMD3 incluidas (66 linhas).
- Tabela de cores de fios: os grupos Laranja e Violeta (seta em cima do numero, na celula Par: `> 37-40` fechado, `v 37-40` aberto (triangulos na tela)) abrem os 9 fios com clique, Enter ou Espaco.
- Campos numericos: espacos em volta de qualquer tipo, sinal opcional e so digitos ASCII; digitos de outros
  alfabetos passam a ser recusados.
- A janela principal e as conversoes BitByte/PTNO nao mudaram.

## Artefatos

`<arch>` = `amd64` ou `arm64`. Os arquivos de cada plataforma existem quando foram gerados em um host daquele
sistema (atalho `build_<os>_<arch>`) e anexados ao release.

- Windows 11, arquivo unico: `nmr5-rtu-bitbyte-java-7.2.0-w11-<arch>-runtime-minimo.exe` ou `-runtime-completo.exe`.
- Windows 11, zip: `nmr5-rtu-bitbyte-java-7.2.0-w11-<arch>-runtime-minimo.zip` ou `-runtime-completo.zip`.
- Windows 11, instalador: `nmr5-rtu-bitbyte-java-7.2.0-w11-<arch>-installer.exe`.
- Debian 13: `nmr5-rtu-bitbyte-java-7.2.0-debian-<arch>.run`, `.zip` e `.deb`.
- macOS: `nmr5-rtu-bitbyte-java-7.2.0-macos-<arch>.dmg` e `.zip`.
- JAR universal (requer Java 25+): `nmr5-rtu-bitbyte-java-7.2.0.jar`.
- Checksums: `SHA256SUMS.txt`.

## Avisos

- Windows: os `.exe` nao tem assinatura de codigo; o SmartScreen pode pedir "Mais informacoes > Executar assim mesmo".
- macOS: sem assinatura Developer ID nem notarizacao: botao direito > Abrir na primeira vez.

Historico completo: `CHANGELOG.md`.
