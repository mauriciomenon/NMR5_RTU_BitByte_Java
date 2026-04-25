# BiByte Conversor (v1.0.0)

BiByte e uma ferramenta de desktop em Java para auxiliar engenheiros de
automacao e controle que trabalham com sistemas SCADA, especificamente com o
protocolo IEC-870-5. A principal funcao da aplicacao e converter valores entre
o formato BitByte e PTNO, alem de fornecer tabelas de consulta para UTRs e
codigos de cores de cabos.

## Visao Geral da Arquitetura

- Java: versao 1.7.
- Build system: Apache Ant.
- IDE: NetBeans.
- UI: Java Swing.
- Empacotamento historico: Launch4j documentado no projeto.

## Estrutura do Projeto

- `src/`: codigo-fonte principal da aplicacao.
- `test/`: testes unitarios com JUnit.
- `dist/`: JAR compilado e documentacao Javadoc.
- `nbproject/`: configuracao do projeto NetBeans.
- `*.xml`: configuracao do Ant e Launch4j.

## Como Compilar e Executar

- Requisitos: JDK 7 e Ant.
- Build: `ant jar`.
- Saida: `dist/Bitbyte.jar`.
