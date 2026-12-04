# Class Diagram (simplified version)

UML diagram of the **RegEx → DFA Visualizer** system, organized by package:

- `exceptions` — custom exceptions
- `views` — Swing UI (`views.automaton`, `views.table`)
- `persistence` — saving and loading files
- `controllers` — conversion algorithms and simulation
- `models` — automata (`models.automaton`) and syntax tree (`models.regex`)

---

## Overview

```mermaid
classDiagram
    direction LR

    %% ===== Package: exceptions =====
    class RuntimeException {
        <<Java>>
    }
    class RegexSyntaxException {
        -errorType: String
        -position: int
        +getErrorType() String
        +getPosition() int
    }
    class FileFormatException
    class AutomatonException
    class InvalidAlphabetException
    RuntimeException <|-- RegexSyntaxException
    RuntimeException <|-- FileFormatException
    RuntimeException <|-- AutomatonException
    RuntimeException <|-- InvalidAlphabetException

    %% ===== Package: views =====
    class MainWindow {
        -converter: Converter
        -repository: Repository~ConversionResult~
        -current: ConversionResult
        -onConvert() void
        -onTestString() void
        -onSave() void
        -onOpenConversion() void
    }
    class SyntaxMenu {
        -target: JTextField
        +insert(text: String) void
    }
    class AutomatonPanel {
        +setDfa(dfa: DFA) void
    }
    class TransitionTableModel {
        -dfa: DFA
        +setDfa(dfa: DFA) void
        +getValueAt(row: int, col: int) Object
    }

    %% ===== Package: persistence =====
    class Repository~T~ {
        <<interface>>
        +save(item: T, file: File) void
        +load(file: File) T
    }
    class JsonRepository {
        -gson: Gson
        +save(r: ConversionResult, file: File) void
        +load(file: File) ConversionResult
    }
    class RegexFileReader {
        +readRegex(file: File)$ String
    }
    Repository <|.. JsonRepository

    %% ===== Package: controllers =====
    class Converter {
        <<interface>>
        +convert(regex: String) ConversionResult
    }
    class RegexConverter {
        -thompson: ThompsonConverter
        -subsets: SubsetConstructor
        -minimizer: Minimizer
        +convert(regex: String) ConversionResult
    }
    class Lexer {
        -regex: String
        +tokenize() List~Token~
        -insertConcatenation(tokens: List~Token~)$ List~Token~
    }
    class Parser {
        -tokens: List~Token~
        +parse() RegexNode
        +toPostfix() List~Token~
        -checkSyntax() void
        -buildTree(postfix: List~Token~)$ RegexNode
        -precedence(type: TokenType)$ int
    }
    class Token {
        -type: TokenType
        -value: char
        -position: int
    }
    class TokenType {
        <<enumeration>>
        SYMBOL
        EPSILON
        UNION
        CONCAT
        KLEENE
        LEFT_PAREN
        RIGHT_PAREN
    }
    class ThompsonConverter {
        +build(root: RegexNode) NFA
    }
    class SubsetConstructor {
        +determinize(nfa: NFA) DFA
    }
    class Minimizer {
        +minimize(dfa: DFA) DFA
        -markDistinguishablePairs(next: int[][], accepting: boolean[])$ boolean[][]
        -leadToMarkedPair(p: int, q: int, next: int[][], marked: boolean[][])$ boolean
        -groupEquivalentStates(distinguishable: boolean[][])$ int[]
    }
    class ConversionResult {
        -regex: String
        -nfa: NFA
        -dfa: DFA
        -minimalDfa: DFA
        +ofMinimal(regex: String, minimalDfa: DFA)$ ConversionResult
        +hasPipeline() boolean
    }
    class SimulationTrace {
        -input: String
        -path: List~State~
        -accepted: boolean
        -stuckAt: int
        +run(dfa: DFA, input: String)$ SimulationTrace
    }

    Converter <|.. RegexConverter
    RegexConverter --> ThompsonConverter : uses
    RegexConverter --> SubsetConstructor : uses
    RegexConverter --> Minimizer : uses
    RegexConverter ..> ConversionResult : creates
    Lexer ..> Token : creates
    Token --> TokenType : type
    RegexConverter ..> Lexer : uses
    RegexConverter ..> Parser : uses
    Parser ..> Token : reads
    Parser ..> RegexNode : builds

    %% ===== Package: models =====
    class RegexNode {
        <<abstract>>
        +buildNFA(nfa: NFA) Fragment
    }
    class SymbolNode {
        -symbol: char
        +isAlphabetSymbol(c: char)$ boolean
        +buildNFA(nfa: NFA) Fragment
    }
    class EpsilonNode {
        +buildNFA(nfa: NFA) Fragment
    }
    class UnionNode {
        -left: RegexNode
        -right: RegexNode
        +buildNFA(nfa: NFA) Fragment
    }
    class ConcatenationNode {
        -left: RegexNode
        -right: RegexNode
        +buildNFA(nfa: NFA) Fragment
    }
    class KleeneNode {
        -child: RegexNode
        +buildNFA(nfa: NFA) Fragment
    }

    RegexNode <|-- SymbolNode
    RegexNode <|-- EpsilonNode
    RegexNode <|-- UnionNode
    RegexNode <|-- ConcatenationNode
    RegexNode <|-- KleeneNode

    class Simulable {
        <<interface>>
        +accepts(input: String) boolean
    }
    class Automaton {
        <<abstract>>
        #states: Set~State~
        #alphabet: Set~Character~
        #initialState: State
        #finalStates: Set~State~
        -nextId: int
        +newState() State
        +addState(state: State) void
        +hasState(state: State) boolean
        +markFinal(state: State) void
        +isFinal(state: State) boolean
    }
    class NFA {
        +EPSILON: char = 'ε'
        -delta: Map~State, Map~Character, Set~State~~~
        +addTransition(from: State, symbol: char, to: State) void
        +epsilonClosure(start: Set~State~) Set~State~
        +move(from: Set~State~, symbol: char) Set~State~
        +accepts(input: String) boolean
    }
    class DFA {
        -delta: Map~State, Map~Character, State~~
        +addTransition(from: State, symbol: char, to: State) void
        +transition(from: State, symbol: char) State
        +accepts(input: String) boolean
    }
    class State {
        -id: int
        +equals(other: Object) boolean
        +hashCode() int
        +toString() String
    }
    class Fragment {
        <<record>>
        -start: State
        -end: State
    }

    Simulable <|.. Automaton
    Automaton <|-- NFA
    Automaton <|-- DFA
    Automaton "1" --> "1..*" State
    Fragment --> State : start, end

    %% ===== Cross-package relations =====
    MainWindow --> Converter
    MainWindow --> Repository
    MainWindow --> ConversionResult
    MainWindow --> SyntaxMenu
    MainWindow --> AutomatonPanel
    MainWindow --> TransitionTableModel
    JsonRepository ..> ConversionResult
    TransitionTableModel --> DFA
    AutomatonPanel ..> DFA
```

---

## Package `exceptions`

```mermaid
classDiagram
    class RuntimeException {
        <<Java>>
    }
    class RegexSyntaxException {
        -errorType: String
        -position: int
        +getErrorType() String
        +getPosition() int
    }
    class FileFormatException
    class AutomatonException
    class InvalidAlphabetException
    RuntimeException <|-- RegexSyntaxException
    RuntimeException <|-- FileFormatException
    RuntimeException <|-- AutomatonException
    RuntimeException <|-- InvalidAlphabetException
```

| Class | Role |
|---|---|
| `RegexSyntaxException` | Lexical or syntax error in the regular expression; carries the error type (`errorType`) and the failing `position`. |
| `FileFormatException` | File that can't be read or written, or that is empty or doesn't have the expected format; can wrap the original cause. |
| `AutomatonException` | Invalid operation on an automaton (unknown state, ε-transition or non-deterministic transition in a DFA, null fragment or tree child). |
| `InvalidAlphabetException` | Symbol outside the alphabet (letters without accents and digits) when a `SymbolNode` is built. |

All of them extend `RuntimeException` (unchecked), so model methods don't need `throws` clauses; the UI catches the ones it needs to report.

---

## Package `views`

```mermaid
classDiagram
    class MainWindow {
        -converter: Converter
        -repository: Repository~ConversionResult~
        -current: ConversionResult
        -onConvert() void
        -onTestString() void
        -onSave() void
        -onOpenConversion() void
    }
    class SyntaxMenu {
        -target: JTextField
        +insert(text: String) void
    }
    class AutomatonPanel {
        +setDfa(dfa: DFA) void
    }
    class TransitionTableModel {
        -dfa: DFA
        +setDfa(dfa: DFA) void
        +getValueAt(row: int, col: int) Object
    }

    MainWindow --> SyntaxMenu
    MainWindow --> AutomatonPanel
    MainWindow --> TransitionTableModel
```

| Class | Role |
|---|---|
| `MainWindow` | Root UI controller; orchestrates conversion, string testing and persistence. |
| `SyntaxMenu` | Inserts regex alphabet symbols into the input field. |
| `AutomatonPanel` | Draws the DFA as a Swing component. |
| `TransitionTableModel` | `TableModel` for the DFA's transitions table. |

The other view classes (`MainMenuBar`, `StatusBar`, `StringTestPanel`, `SimulationPlayer`, `SectionPanel`, `FileDialogs`, `Theme`, `AutomatonLayout`, `TransitionTable`) are helpers of `MainWindow` and are left out of this simplified diagram.

---

## Package `persistence`

```mermaid
classDiagram
    class Repository~T~ {
        <<interface>>
        +save(item: T, file: File) void
        +load(file: File) T
    }
    class JsonRepository {
        -gson: Gson
        +save(r: ConversionResult, file: File) void
        +load(file: File) ConversionResult
    }
    class RegexFileReader {
        +readRegex(file: File)$ String
    }
    Repository <|.. JsonRepository
```

| Class | Role |
|---|---|
| `Repository<T>` | Generic save/load-by-file contract. |
| `JsonRepository` | Saves and loads a `ConversionResult` (the regex and its minimal DFA) as JSON, with Gson. |
| `RegexFileReader` | Reads the regex from the first line of a `.txt` file. |

---

## Package `controllers`

```mermaid
classDiagram
    direction LR

    class Converter {
        <<interface>>
        +convert(regex: String) ConversionResult
    }
    class RegexConverter {
        -thompson: ThompsonConverter
        -subsets: SubsetConstructor
        -minimizer: Minimizer
        +convert(regex: String) ConversionResult
    }
    class Lexer {
        -regex: String
        +tokenize() List~Token~
        -insertConcatenation(tokens: List~Token~)$ List~Token~
    }
    class Parser {
        -tokens: List~Token~
        +parse() RegexNode
        +toPostfix() List~Token~
        -checkSyntax() void
        -buildTree(postfix: List~Token~)$ RegexNode
        -precedence(type: TokenType)$ int
    }
    class Token {
        -type: TokenType
        -value: char
        -position: int
    }
    class TokenType {
        <<enumeration>>
        SYMBOL
        EPSILON
        UNION
        CONCAT
        KLEENE
        LEFT_PAREN
        RIGHT_PAREN
    }
    class ThompsonConverter {
        +build(root: RegexNode) NFA
    }
    class SubsetConstructor {
        +determinize(nfa: NFA) DFA
    }
    class Minimizer {
        +minimize(dfa: DFA) DFA
        -markDistinguishablePairs(next: int[][], accepting: boolean[])$ boolean[][]
        -leadToMarkedPair(p: int, q: int, next: int[][], marked: boolean[][])$ boolean
        -groupEquivalentStates(distinguishable: boolean[][])$ int[]
    }
    class ConversionResult {
        -regex: String
        -nfa: NFA
        -dfa: DFA
        -minimalDfa: DFA
        +ofMinimal(regex: String, minimalDfa: DFA)$ ConversionResult
        +hasPipeline() boolean
    }
    class SimulationTrace {
        -input: String
        -path: List~State~
        -accepted: boolean
        -stuckAt: int
        +run(dfa: DFA, input: String)$ SimulationTrace
    }

    Converter <|.. RegexConverter
    RegexConverter --> ThompsonConverter : uses
    RegexConverter --> SubsetConstructor : uses
    RegexConverter --> Minimizer : uses
    RegexConverter ..> ConversionResult : creates
    Lexer ..> Token : creates
    Token --> TokenType : type
    RegexConverter ..> Lexer : uses
    RegexConverter ..> Parser : uses
    Parser ..> Token : reads
```

**Conversion pipeline**

1. `Lexer` → produces `List<Token>`.
2. `Parser` → checks the syntax and builds a `RegexNode` tree (postfix → tree).
3. `ThompsonConverter` → tree to `NFA`.
4. `SubsetConstructor` → `NFA` to a partial `DFA` (no sink state).
5. `Minimizer` → minimal `DFA` (distinguishable-pairs table; the sink state is left out and states are numbered `q0, q1…` from the initial one).
6. `RegexConverter` packages everything into `ConversionResult`.

`SimulationTrace` walks the minimal DFA with a test string and keeps the visited states, so the UI can animate them.

---

## Package `models`

### Regex syntax tree

```mermaid
classDiagram
    class RegexNode {
        <<abstract>>
        +buildNFA(nfa: NFA) Fragment
    }
    class SymbolNode {
        -symbol: char
        +isAlphabetSymbol(c: char)$ boolean
        +buildNFA(nfa: NFA) Fragment
    }
    class EpsilonNode {
        +buildNFA(nfa: NFA) Fragment
    }
    class UnionNode {
        -left: RegexNode
        -right: RegexNode
        +buildNFA(nfa: NFA) Fragment
    }
    class ConcatenationNode {
        -left: RegexNode
        -right: RegexNode
        +buildNFA(nfa: NFA) Fragment
    }
    class KleeneNode {
        -child: RegexNode
        +buildNFA(nfa: NFA) Fragment
    }

    RegexNode <|-- SymbolNode
    RegexNode <|-- EpsilonNode
    RegexNode <|-- UnionNode
    RegexNode <|-- ConcatenationNode
    RegexNode <|-- KleeneNode
```

### Automata

```mermaid
classDiagram
    class Simulable {
        <<interface>>
        +accepts(input: String) boolean
    }
    class Automaton {
        <<abstract>>
        #states: Set~State~
        #alphabet: Set~Character~
        #initialState: State
        #finalStates: Set~State~
        -nextId: int
        +newState() State
        +addState(state: State) void
        +hasState(state: State) boolean
        +markFinal(state: State) void
        +isFinal(state: State) boolean
    }
    class NFA {
        +EPSILON: char = 'ε'
        -delta: Map~State, Map~Character, Set~State~~~
        +addTransition(from: State, symbol: char, to: State) void
        +epsilonClosure(start: Set~State~) Set~State~
        +move(from: Set~State~, symbol: char) Set~State~
        +accepts(input: String) boolean
    }
    class DFA {
        -delta: Map~State, Map~Character, State~~
        +addTransition(from: State, symbol: char, to: State) void
        +transition(from: State, symbol: char) State
        +accepts(input: String) boolean
    }
    class State {
        -id: int
        +equals(other: Object) boolean
        +hashCode() int
        +toString() String
    }
    class Fragment {
        <<record>>
        -start: State
        -end: State
    }

    Simulable <|.. Automaton
    Automaton <|-- NFA
    Automaton <|-- DFA
    Automaton "1" --> "1..*" State
    Fragment --> State : start, end
```

| Class | Role |
|---|---|
| `Simulable` | Contract for accepting/rejecting input strings. |
| `Automaton` | Common base: states, alphabet, initial and final states; `newState()` hands out unique ids for both NFA and DFA. |
| `NFA` | Nondeterministic automaton with ε-transitions. |
| `DFA` | Deterministic automaton; it can be partial, and `transition` returns `null` when a symbol has no transition. |
| `State` | Final class; identity by `id`. |
| `Fragment` | Record with the `(start, end)` pair used by Thompson's construction when building the NFA. |

---

## Key cross-package relations

| Source | Target | Type |
|---|---|---|
| `views.MainWindow` | `controllers.Converter` | association |
| `views.MainWindow` | `persistence.Repository<ConversionResult>` | association |
| `views.MainWindow` | `controllers.ConversionResult` | association |
| `views.automaton.AutomatonPanel` | `models.automaton.DFA` | dependency |
| `views.table.TransitionTableModel` | `models.automaton.DFA` | association |
| `persistence.JsonRepository` | `controllers.ConversionResult` | dependency |
| `controllers.RegexConverter` | `models.regex.RegexNode`, `NFA`, `DFA` | dependency |
