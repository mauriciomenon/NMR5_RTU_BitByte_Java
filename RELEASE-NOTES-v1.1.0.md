# BiByte Conversor (v1.1.0)

Refatoracao de qualidade de codigo e adicao de testes.

- UI (`MyJFrame.java`): renomeacao de campos, remocao de boilerplate, lambdas
  no `EventQueue` e tratamento de excecoes unificado.
- Listener: `MeuListener` ajustado para novos campos e `errorLabel`.
- Logica (`Calculos.java`): funcoes mais puras, sem `JOptionPane`.
- Testes: `test/operacoes/CalculosTest.java` com JUnit 4.

Como compilar: `ant jar`.

Saida: `dist/Bitbyte.jar`.
