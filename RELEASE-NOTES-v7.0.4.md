# BitByte 7.0.4

Data: 2026-11-13

## Correcoes

- Tabelas de UTR e de cores de fios: colunas numericas agora ordenam como numero (1, 2, 10), texto depois.
- Numero valido fora das faixas conhecidas (ou endereco invalido para ponto duplo) agora mostra
  "Valor fora das faixas conhecidas ou endereco invalido", em vez de pedir "um numero valido".
- O rotulo de erro nao corta mais o layout na primeira mensagem.
- Conversoes BitByte/PTNO sem alteracao (conferidas contra a referencia; 106 testes).

## Distribuicao

- Windows: executavel unico, duplo clique, sem Java instalado:
  - `BitByte-7.0.4-w11-amd64-runtime-minimo.exe` (~33 MB, runtime jlink com java.base, java.desktop, java.logging)
  - `BitByte-7.0.4-w11-amd64-runtime-completo.exe` (~46 MB)
  - zips equivalentes com a pasta do app.
- Debian amd64: `BitByte-7.0.4-debian-amd64.run` (arquivo unico), `.zip` e `.deb` com runtime minimo
  (~33 MB; antes ~170 MB). O pacote continua com o nome `bibyte` e atualiza versoes anteriores.
- JAR universal: `BitByte-7.0.4.jar` (requer Java 25+; instaladores do JRE em `runtimes/`).

## Build e CI

- Atalhos na raiz por SO/arquitetura (`build_w11_amd64.ps1`, `build_debian_amd64.sh`, ...): limpam,
  testam e geram todos os distribuiveis em `dist/<os>/<arch>/`.
- `prepareRelease` nao apaga mais produtos ja gerados e nao exige WiX.
- Workflow de release: anexa o `.deb` (antes ficava de fora), usa a tag correta em execucao manual,
  permissoes minimas e actions fixadas por SHA. O CI estava falhando desde junho (`gradlew` sem permissao de execucao).
- JUnit 6.1.3.

## Pendente de confirmacao no documento-fonte

- UTR506 com Link "1" (vizinhas seguem o numero Logic) e cabo grupo II Laranja com fio "61-99"
  (padrao sugere "61-69"). Valores mantidos como no original; conferir no 6006DC07199E.
