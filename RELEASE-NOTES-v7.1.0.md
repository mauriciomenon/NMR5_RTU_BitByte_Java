# NMR5 RTU BitByte (Java) 7.1.0

Data: 2026-11-14

## Novo nome

- O app passa a se chamar `NMR5 RTU BitByte (Java)`; todo arquivo de release, executavel e pacote comeca com
  `nmr5-rtu-bitbyte-java`. As outras duas implementacoes da mesma ferramenta sao `nmr5-rtu-bitbyte-python` e
  `nmr5-rtu-bitbyte-cpp`; as tres podem ficar instaladas juntas.
- Atualizacao a partir da 7.0.x: o instalador do Windows desinstala sozinho o "BitByte" antigo; o `.deb`
  `nmr5-rtu-bitbyte-java` remove os pacotes `bibyte` e `bitbyte`. O app nao grava configuracao: nada a migrar.
- Conversoes BitByte/PTNO e tabelas sem alteracao.

## Novidades

- Titulo da janela com nome e versao; tela Ajuda > Sobre (nome, versao, funcao, Java em uso, autor, link do codigo).
- `.deb`: comando `nmr5-rtu-bitbyte-java`, atalho de menu com icone, app em `/opt/nmr5-rtu-bitbyte-java/`.
- `.run` do Debian: confere a extracao contra um manifesto a cada execucao, restaura arquivos faltando e apaga
  extracoes antigas que nao estao abertas.
- Windows: instala em `C:\Program Files\NMR5 RTU BitByte (Java)\`.

## Artefatos

`<arch>` = `amd64` ou `arm64`. Os arquivos de cada plataforma existem quando foram gerados em um host daquele
sistema (atalho `build_<os>_<arch>`) e anexados ao release.

- Windows 11, arquivo unico: `nmr5-rtu-bitbyte-java-7.1.0-w11-<arch>-runtime-minimo.exe` ou `-runtime-completo.exe`.
- Windows 11, zip: `nmr5-rtu-bitbyte-java-7.1.0-w11-<arch>-runtime-minimo.zip` ou `-runtime-completo.zip`.
- Windows 11, instalador: `nmr5-rtu-bitbyte-java-7.1.0-w11-<arch>-installer.exe`.
- Debian 13: `nmr5-rtu-bitbyte-java-7.1.0-debian-<arch>.run`, `.zip` e `.deb`.
- macOS: `nmr5-rtu-bitbyte-java-7.1.0-macos-<arch>.dmg` e `.zip`.
- JAR universal (requer Java 25+): `nmr5-rtu-bitbyte-java-7.1.0.jar`.
- Checksums: `SHA256SUMS.txt`.

## Avisos

- Windows: os `.exe` nao tem assinatura de codigo; o SmartScreen pode pedir "Mais informacoes > Executar assim mesmo".
- macOS: sem assinatura Developer ID nem notarizacao: botao direito > Abrir na primeira vez.

Historico completo: `CHANGELOG.md`.
