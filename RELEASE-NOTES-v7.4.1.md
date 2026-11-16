# NMR5 RTU BitByte (Java) 7.4.1

Data: 2026-11-15

## Correcoes

- Linha selecionada das tabelas legivel nos 6 temas (antes o texto selecionado ficava quase da cor da selecao).
- Janela de tabela nunca maior que a area util da tela (a de UTRs passava da barra de tarefas em telas 1080p).
- README para quem recebe o programa: qual arquivo baixar, como usar cada tela, CSV externo, versoes testadas e
  limitacoes conhecidas.

## Qual arquivo baixar

- Windows 11 x64 sem instalar: `nmr5-rtu-bitbyte-java-7.4.1-w11-amd64-runtime-minimo.exe` (duplo clique; nao pede
  administrador). Se nao abrir: `-runtime-completo.exe`. Pasta portatil: `-runtime-minimo.zip`.
- Windows 11 x64 instalado (pede administrador): `nmr5-rtu-bitbyte-java-7.4.1-w11-amd64-installer.exe`; atualiza a
  versao anterior no lugar.
- Debian 13 amd64: `nmr5-rtu-bitbyte-java-7.4.1-debian-amd64.run`, `.deb` ou `.zip`.
- Qualquer sistema com Java 25+: `nmr5-rtu-bitbyte-java-7.4.1.jar`.
- Checksums: `SHA256SUMS.txt`.

## Avisos

- Windows: os `.exe` nao tem assinatura de codigo; o SmartScreen pode pedir "Mais informacoes > Executar assim mesmo".
- O tema escolhido fica gravado nas Java Preferences do usuario (no Windows, chave do usuario no registro).
- Limitacoes conhecidas: secao "Limitacoes conhecidas" do README.

Historico completo: `CHANGELOG.md`.
