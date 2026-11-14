# BitByte 7.0.5

Data: 2026-11-13

## Correcoes

- Tabela "Cores de Fios": grupo II Laranja (pares 21-24) e fio 61-69, nao 61-99, conforme o documento
  Itaipu 6006-DC-7199-E R1. A copia do documento esta em `docs/6006-DC-7199-E_R1.pdf`, o titulo da janela
  cita o codigo como impresso e um teste fixa as faixas do documento.
- Conversoes BitByte/PTNO sem alteracao.

## Build reproduzivel

- `tools/versions.env` fixa o Temurin JDK 25.0.5+8 (URL e SHA-256 por plataforma) e o Gradle 9.5.1.
- Os atalhos `build_<os>_<arch>` baixam e conferem o JDK em `.tools/`, ignoram JDKs do sistema e
  registram a origem de cada ferramenta; o wrapper do Gradle confere o SHA-256 da distribuicao.
- Runtime do pacote Debian agora e o Temurin (antes o OpenJDK do Debian).
- CI com runners `ubuntu-26.04`.

## Distribuicao

- Windows: `BitByte-7.0.5-w11-amd64-runtime-minimo.exe` e `-runtime-completo.exe` (arquivo unico, sem Java instalado) e zips.
- Debian amd64: `BitByte-7.0.5-debian-amd64.run` (arquivo unico), `.zip` e `.deb` (pacote `bibyte`).
- JAR universal (variante thin, requer Java 25+): `BitByte-7.0.5.jar`.

## Pendente

- UTR506 com Link "1": conferir na configuracao do SCADA NMR5 (origem da tabela de UTRs).
