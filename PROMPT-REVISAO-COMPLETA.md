# Prompt de Revisão Completa — BiByte Java v7.0.1

Copie o bloco abaixo e cole no seu agente de IA com acesso ao repositório.

---

## Contexto do Projeto

**BiByte Conversor** — aplicação desktop Java (Swing) para engenheiros de automação SCADA (IEC-870-5). Converte valores entre formatos "BitByte" e "PTNO" e oferece tabelas de consulta rápida (UTRs e códigos de cores de cabos).

- **Repositório**: `BiByte_java/` (raiz)
- **Versão corrente**: `7.0.1` (definida em `gradle.properties` como `projVersion=7.0.0`; tag `v7.0.1` existe)
- **Build principal**: Gradle (Java 25, JUnit 5) — `gradle build`
- **Build legado**: Ant (`build.xml`, pasta `Bitbyte/`) — mantido para compatibilidade
- **Execução**: `gradle run` ou `java -jar build/libs/BiByte-<versao>.jar`
- **Main class**: `bitbyte.MyJFrame`
- **Empacotamento nativo**: jpackage (EXE/MSI/DMG/DEB), jlink (JRE portátil), Launch4j (slim EXE)
- **CI**: GitHub Actions (`.github/workflows/`)
- **Sem gradlew**: não existe `gradlew` no repositório; depende de Gradle instalado globalmente.

## Estrutura Atual

```
BiByte_java/
├── src/                          # 12 arquivos .java (~1.040 LOC)
│   ├── bitbyte/MyJFrame.java     # UI principal (306 LOC)
│   ├── operacoes/Calculos.java   # Lógica de conversão (178 LOC)
│   ├── rtu_location/             # Tabelas RTU e cores de cabos
│   └── utils/                    # Listeners e utilitários Swing
├── test/                         # 7 arquivos .java (JUnit 5)
├── Bitbyte/                      # Snapshot legado (NÃO usar como fonte)
├── build.gradle / settings.gradle / gradle.properties
├── distribution.gradle           # Tarefas de empacotamento (jpackage, jlink, Launch4j)
├── scripts/                      # Scripts de build nativo
├── release/                      # Checklists e notas de release
├── .github/workflows/            # CI
└── README.md                     # Documentação extensa
```

---

## Tarefa: Revisão Completa do Projeto

Execute os seguintes blocos de análise em sequência. Para cada bloco, reporte **status** (✅ / ⚠️ / ❌), **achados** e **recomendações concretas**.

---

### Bloco 1 — Sanidade do Código-fonte (`src/`)

1. **Compilação**: tente compilar com `javac` (Java 25) ou `gradle build`. Reporte erros ou warnings.
2. **Qualidade do código**:
   - Revisão de `Calculos.java`: funções puras? efeitos colaterais? tratamento de edge cases?
   - Revisão de `MyJFrame.java`: vazamento de recursos (listeners, windows)? uso correto de Swing threading (EDT)?
   - Revisão de `rtu_location/`: acoplamento com UI? responsabilidade única?
   - Revisão de `utils/` (MeuListener, ListenerRaw, WindowUtilities): contratos claros? null-safety?
3. **UTF-8 e encoding**: todos os arquivos estão em UTF-8 sem BOM?
4. **Imports e dependências**: unused imports? dependência apenas de JRE (sem libs externas no runtime)?
5. **Recursos estáticos**: arquivos `.form`, `.properties`, ícones — estão referenciados corretamente? Existem paths hardcoded?

### Bloco 2 — Testes (`test/`)

1. **Cobertura**: quais classes/pacotes têm testes? Quais não têm?
   - `Calculos.java` → `CalculosTest.java`, `CalculosEdgeTest.java`
   - `ColumnAutoSizer.java` → `ColumnAutoSizerTest.java`
   - `ListenerRaw.java`, `MeuListener.java`, `WindowUtilities.java` → testes correspondentes
   - `MyJFrame.java` → testes de UI? (Swing é difícil de testar; acceptable?)
   - `StaticTableModel.java`, `TableData.java`, `TablePanelSupport.java`, `TableCableColor.java`, `TableCableColorLauncher.java`, `TableRTU.java` → sem testes?
2. **Qualidade dos testes**: assertions claros? edge cases? parametrizados (JUnit 5 `@ParameterizedTest`)?
3. **Execução**: tente `gradle test`. Todos passam? Há flakes?
4. **Gap de cobertura**: priorize quais classes sem teste são mais críticas.

### Bloco 3 — Build e Configuração (Gradle)

1. **`build.gradle`**:
   - Toolchain Java 25 configurado corretamente?
   - `sourceSets` mapeia `src/` e `test/`?
   - Manifest `Main-Class` correto?
   - JUnit 5 configurado (platform launcher)?
   - encoding UTF-8?
2. **`gradle.properties`**: versão e main class consistentes?
3. **`settings.gradle`**: rootProject name correto?
4. **`distribution.gradle`** e `distribution-utils.gradle`:
   - Tarefas de empacotamento (packageWinExe, packageWinMsi, packageMacDmg, packageDeb) — scripts existem?
   - Tarefa `prepareRelease` — lógica de coleta e checksums?
   - Validação de inputs (requireExistingFile)?
5. **Ausência de `gradlew`**: isso é um problema? Recomende adicionar Gradle Wrapper.

### Bloco 4 — Build Legado (Ant)

1. **`build.xml`** na raiz: ainda funcional? Compatível com qual Java?
2. **`Bitbyte/`**: snapshot legado — há código ou recurso aqui que NÃO existe em `src/`? Isso deve ser consolidado ou removido?
3. **`nbproject/`**: NetBeans metadata — ainda necessário? Pode ser removido sem perder funcionalidade?

### Bloco 5 — Scripts de Empacotamento (`scripts/`)

1. **Verifique cada script** (jpackage-*.sh, jpackage-*.ps1, jlink-*.sh, jlink-*.ps1, launch4j-win.ps1):
   - Variáveis de ambiente esperadas (APP_NAME, VERSION, JAR_DIR, MAIN_JAR, MAIN_CLASS, ICON, DEST)?
   - Paths hardcoded que possam quebrar?
   - Tratamento de erros?
   - Compatibilidade com Java 25?
2. **`ValidatePackageEnv.java`**: ainda relevante? Consistente com os scripts atuais?

### Bloco 6 — CI/CD (`.github/workflows/`)

1. **`release-build.yml`**: está correto para tags v7.x (Gradle + Java 25)?
2. **`ci.yml`**: dispara em quais eventos? Testa o quê?
3. **`publish-release.yml`** e **`pr-arena-workflow.yml`**: propósito e status?
4. **`secret_scan.yml`**: hardening de segurança aplicado (pinned actions, etc.)?
5. **Workflows orfãos ou duplicados?**

### Bloco 7 — Documentação

1. **`README.md`**: está atualizado com v7.0.1? Inconsistências com o estado real?
2. **Notas de release** (`RELEASE-NOTES-*.md`, `release/`): completas?
3. **`RELEASE-DISTRIBUTION.md`**: reflete a distribuição atual?
4. **Informação duplicada**: o README é muito extenso e repetitivo. Recomende consolidação.

### Bloco 8 — Git e Release

1. **Branch ativa**: `main` — há commits não commitados? Arquivos untracked?
2. **Tags**: `v7.0.0` e `v7.0.1` existem. `projVersion` em `gradle.properties` está correto?
3. **`.gitignore`**: arquivos de build/IDE corretamente ignorados?
4. **Histórico recente**: commits de refatoração, fix, security — parecem consistentes?

---

### Bloco 9 — Veredito: Condições de Criar Executáveis

Com base nos blocos acima, responda:

1. **O projeto compila sem erros?** (Sim/Não + detalhes)
2. **Os testes passam?** (Sim/Não + detalhes)
3. **O JAR é funcional?** (Main-Class correto? Dependências resolveu?)
4. **Os scripts de empacotamento estão prontos?** (Sem paths quebrados, vars consistentes)
5. **A CI está configurada para publicar release?** (Workflow correto, secrets, permissões)
6. **A documentação está sincronizada?** (Versão, comandos, artefatos)
7. **Há blockers para gerar executáveis (EXE/MSI/DMG/DEB/JAR)?** Liste-os.
8. **Há recomendações de melhoria antes do release?** Priorize (critical/high/low).

---

### Formato de Saída Esperado

Para cada bloco:
```
### Bloco N — [Título]
**Status**: ✅ | ⚠️ | ❌

**Achados**:
- item 1
- item 2

**Recomendações**:
- [CRITICAL] ...
- [HIGH] ...
- [LOW] ...
```

Finalize com um **sumário executivo** (1-2 parágrafos) e um **checklist de ação** ordenado por prioridade.

---

## Notas para o Agente

- Não modifique arquivos. Esta é uma revisão **read-only**.
- Se possível, execute `gradle build` e `gradle test` para validar (Gradle deve estar disponível no ambiente; se não, tente `javac` direto).
- Considere que o ambiente atual é Linux (WSL), portanto tarefas Windows/macOS não podem ser executadas — apenas inspecionadas.
- A pasta `Bitbyte/` é um snapshot legado e não deve ser usada como fonte de verdade.
