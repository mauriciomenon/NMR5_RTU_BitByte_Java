# NMR5 RTU BitByte (Java) 7.4.0

Data: 2026-11-15

## Novidades

- Menu `Configuracoes > Tema`: Gruvbox (padrao), Escuro, Claro, Cinza, Azul e Dracula, os mesmos dos apps Python e
  C++. O tema escolhido fica gravado e volta na proxima execucao.
- `Ajuda > Sobre` mostra o numero e a data do build.
- Menu `Editar` em cada janela de tabela, com `Selecionar tudo`; Ctrl+Shift+C copia as linhas; duplo clique copia
  o valor.
- `Ferramentas > Limpar filtros/calculos` e `Tabelas > Localizacao das UTRs` / `Cores dos cabos`.
- Conversor avisa `SOSTAT`, `2WAY sem timestamp` e `PseudoPoint retorna PTNO 0`.
- Tabela de cores: copia sem `9 condutores`, seta ou recuo; a pesquisa acha um grupo fechado pelo texto de um fio.
- Nenhuma coluna cortada (inclusive IP e Porta na janela de canais).
- Dados externos opcionais em CSV (`data/rtu_rows.csv`, `data/cable_rows.csv`, `data/rtu_channel_rows.csv`).
- Exe unico: runtime minimo e completo nao apagam mais o cache um do outro; caches com nomes antigos sao limpos.

## Artefatos

`<arch>` = `amd64` ou `arm64`. Os arquivos de cada plataforma existem quando foram gerados em um host daquele
sistema (atalho `build_<os>_<arch>`) e anexados ao release.

- Windows 11, arquivo unico: `nmr5-rtu-bitbyte-java-7.4.0-w11-<arch>-runtime-minimo.exe` ou `-runtime-completo.exe`.
- Windows 11, zip: `nmr5-rtu-bitbyte-java-7.4.0-w11-<arch>-runtime-minimo.zip` ou `-runtime-completo.zip`.
- Windows 11, instalador: `nmr5-rtu-bitbyte-java-7.4.0-w11-<arch>-installer.exe`.
- Debian 13: `nmr5-rtu-bitbyte-java-7.4.0-debian-<arch>.run`, `.zip` e `.deb`.
- macOS: `nmr5-rtu-bitbyte-java-7.4.0-macos-<arch>.dmg` e `.zip`.
- JAR universal (requer Java 25+): `nmr5-rtu-bitbyte-java-7.4.0.jar`.
- Checksums: `SHA256SUMS.txt`.

## Avisos

- Windows: os `.exe` nao tem assinatura de codigo; o SmartScreen pode pedir "Mais informacoes > Executar assim mesmo".
- macOS: sem assinatura Developer ID nem notarizacao: botao direito > Abrir na primeira vez.
- O tema fica gravado nas Java Preferences do usuario (no Windows, chave do usuario no registro).

Historico completo: `CHANGELOG.md`.
