# Privacy Expression Compiler & Visualizer GUI using Lexical Analysis, LL(1), Operator-Precedence, and SLR(1) Parsing

An academic-grade Compiler Design project in Java featuring both a command-line pipeline and a modern **Java Swing Visualizer GUI (`Privacy Compiler Visualizer`)** that demonstrates a complete compiler pipeline for **Privacy Expressions** containing **11 symbolic privacy functions**.

---

## 1. Project Overview & Objective

The primary objective of this project is to demonstrate the fundamental stages of compiler construction and parsing techniques applied to modern domain-specific expressions. The compiler parses expressions containing privacy budget calculations, differential noise additions, risk models, and trust scores.

### Supported 11 Privacy Functions
1. `privacyBudget()`
2. `addNoise()`
3. `secureAggregate()`
4. `dataProtectionLevel()`
5. `noiseStrength()`
6. `clientTrust()`
7. `exposureRisk()`
8. `communicationFrequency()`
9. `securityBonus()`
10. `privacyRisk()`
11. `anonymizeData()`

---

## 2. Benchmark Demonstration Expression

```text
PrivacyScore = (privacyBudget() * dataProtectionLevel()) + (noiseStrength() * clientTrust()) - exposureRisk() / communicationFrequency() + securityBonus()
```

---

## 3. Privacy Compiler Visualizer GUI

Launch the desktop application to visually inspect compiler phases:

```text
java -cp bin VisualizerMain
```
or via the batch script:
```cmd
run.bat gui
```

### Visualizer Features
1. **Dashboard View**: Real-time status cards (`✓ ACCEPTED` / `✗ REJECTED`) across Lexical Analysis, Recursive Descent, LL(1), Operator Precedence, SLR(1), and summary metrics.
2. **Token Stream & Flow**: Visual interactive 5-stage pipeline diagram and scrollable token cards displaying Lexeme, TokenType, Index, and Column position.
3. **Parse Tree Canvas**: Custom `Graphics2D` derivation tree visualizer with Zoom In (+), Zoom Out (-), Reset View, and Mouse Dragging / Panning.
4. **LL(1) Predictive Parser**: JTables for FIRST & FOLLOW sets, LL(1) Parsing Table $M[A, a]$, and an Interactive Step-by-Step Trace Animator.
5. **Operator Precedence**: Precedence Relation Matrix JTable ($<, =, >$) and Shift-Reduce Handle Reduction Animator highlighting handle substitutions ($E + T \rightarrow E$).
6. **SLR(1) & LR(0) Automaton**:
   - Interactive **LR(0) Canonical Automaton Diagram Canvas** showing state boxes ($I_0, I_1, \dots$), item sets, transitions, clickable state inspector, zooming, and panning.
   - SLR ACTION & GOTO Table JTable.
   - Interactive Step-by-Step SLR Trace Animator.
7. **Supported 11 Privacy Functions**: Graphical card grid for all 11 built-in privacy functions with interactive specification inspector.
8. **Parser Comparison Dashboard**: Visual status cards and side-by-side architectural feature matrix table.
9. **Visual Error Reporting**: Clear syntax error logging panel for invalid expressions.

---

## 4. Formal Grammar Specifications

### Conceptual Left-Recursive Grammar (SLR & Operator Precedence)
```text
S  -> ID = E

E  -> E + T
    | E - T
    | T

T  -> T * F
    | T / F
    | F

F  -> ( E )
    | ID
    | NUM
    | FUNC ( )
```

### LL(1) Transformed Grammar (Eliminated Left-Recursion)
```text
S  -> ID = E

E  -> T E'

E' -> + T E'
    | - T E'
    | ε

T  -> F T'

T' -> * F T'
    | / F T'
    | ε

F  -> ( E )
    | ID
    | NUM
    | FUNC ( )
```

---

## 5. Directory Structure

```text
PrivacyCompiler/
├── src/
│   ├── lexer/
│   │   ├── TokenType.java
│   │   ├── Token.java
│   │   ├── PrivacyFunctionRegistry.java
│   │   └── Lexer.java
│   │
│   ├── grammar/
│   │   ├── SymbolType.java
│   │   ├── GrammarSymbol.java
│   │   ├── Production.java
│   │   ├── Grammar.java
│   │   └── FirstFollow.java
│   │
│   ├── tree/
│   │   └── ParseTreeNode.java
│   │
│   ├── parser/
│   │   ├── RecursiveDescentParser.java
│   │   ├── LL1Parser.java
│   │   ├── OperatorPrecedenceParser.java
│   │   └── SLRParser.java
│   │
│   ├── visualization/
│   │   ├── AnalysisResult.java
│   │   ├── MainFrame.java
│   │   ├── DashboardPanel.java
│   │   ├── TokenPanel.java
│   │   ├── ParseTreePanel.java
│   │   ├── LL1Panel.java
│   │   ├── OperatorPrecedencePanel.java
│   │   ├── SLRPanel.java
│   │   ├── SLRStatePanel.java
│   │   ├── FunctionPanel.java
│   │   ├── ComparisonPanel.java
│   │   ├── PipelinePanel.java
│   │   ├── StatusPanel.java
│   │   └── AboutPanel.java
│   │
│   ├── tests/
│   │   └── ParserTest.java
│   │
│   ├── VisualizerMain.java
│   └── Main.java
│
├── lexer/
│   └── privacy_functions.l
│
├── README.md
└── run.bat
```

---

## 6. Compilation & Execution Instructions

### Prerequisites
- Java Development Kit (JDK 8 or higher)
- Windows Command Prompt or PowerShell

### Easy Run (Windows Batch Script)

- Run CLI mode:
  ```cmd
  run.bat
  ```

- Run Swing GUI mode:
  ```cmd
  run.bat gui
  ```

### Manual Commands

1. Compile all Java source files with UTF-8 encoding:
   ```cmd
   javac -encoding UTF-8 -d bin -sourcepath src src/lexer/*.java src/grammar/*.java src/tree/*.java src/parser/*.java src/tests/*.java src/visualization/*.java src/VisualizerMain.java src/Main.java
   ```

2. Run Automated Test Suite:
   ```cmd
   java -cp bin tests.ParserTest
   ```

3. Run Main CLI Compiler Pipeline:
   ```cmd
   java -cp bin Main
   ```

4. Launch Swing Visualizer GUI:
   ```cmd
   java -cp bin VisualizerMain
   ```
   or:
   ```cmd
   java -cp bin Main --gui
   ```

---

## 7. How to Add a 12th Privacy Function

To add a new privacy function (e.g. `differentialPrivacy()`), follow these 2 steps:

1. **Register in `PrivacyFunctionRegistry.java`**:
   ```java
   PrivacyFunctionRegistry.registerFunction("differentialPrivacy");
   ```
2. **Grammar Update**:
   No changes are required in the parser code! The lexer dynamically checks `PrivacyFunctionRegistry.isPrivacyFunction(name)` when `()` follows, classifying it as a valid `FUNCTION` token.

---

## 8. Final Parser Comparison Matrix

| Feature | Recursive Descent | LL(1) | Operator Precedence | SLR(1) |
| :--- | :--- | :--- | :--- | :--- |
| **Parsing Type** | Top-Down | Top-Down | Bottom-Up | Bottom-Up |
| **Function Calls** | Supported | Supported | Supported (Atomic) | Supported |
| **Arithmetic Expressions** | Supported | Supported | Supported | Supported |
| **Parentheses** | Supported | Supported | Supported | Supported |
| **FIRST / FOLLOW** | Implicit | Explicit | Not Required | Explicit |
| **Explicit Stack** | Call Stack | `Stack<GrammarSymbol>` | `List<String>` | `Stack<State, Symbol>` |
| **Parse Tree** | Explicit Tree | Derivation Tree | Reduction History | Syntax Tree |
| **Grammar Restrictions** | No Left Recursion | LL(1) (No LR / Amb) | Operator Grammar | SLR(1) (No S/R, R/R) |
| **Error Handling** | Method Exceptions | Table Gaps | Relation Gaps | Error Entries |
| **Extensibility** | High | High | Medium | High |
| **Implementation Effort** | Low | Medium | Medium | High |
