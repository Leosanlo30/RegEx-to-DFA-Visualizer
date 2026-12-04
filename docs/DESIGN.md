# Design

Software-design document for **Regex DFA Visualizer**. Covers the package layout, the classes with their attributes and methods, and how inheritance, polymorphism, and interfaces are applied.

Visibility notation used throughout: `+` public, `-` private, `#` protected. Getters, setters, and constructors are omitted. Class and method names are the ones used in the code.

## 1. Class breakdown by package

### `models.automaton` — Finite automata

#### `Automaton` (abstract base)

| Visibility | Member |
|------------|--------|
| `#` | `states` |
| `#` | `alphabet` |
| `#` | `initialState` |
| `#` | `finalStates` |
| `-` | `nextId` |
| `+` | `newState()` |
| `+` | `addState(state : State)` |
| `+` | `hasState(state : State)` |
| `+` | `markFinal(state : State)` |
| `+` | `isFinal(state : State)` |

#### `Simulable` «interface»

| Visibility | Member |
|------------|--------|
| `+` | `accepts(input : String)` |

#### `NFA`

| Visibility | Member |
|------------|--------|
| `+` | `EPSILON` |
| `-` | `delta` |
| `+` | `addTransition(from : State, symbol : char, to : State)` |
| `+` | `epsilonClosure(start : Set<State>)` |
| `+` | `move(from : Set<State>, symbol : char)` |
| `+` | `accepts(input : String)` |

#### `DFA`

| Visibility | Member |
|------------|--------|
| `-` | `delta` |
| `+` | `addTransition(from : State, symbol : char, to : State)` |
| `+` | `transition(from : State, symbol : char)` |
| `+` | `accepts(input : String)` |

#### `State` (final)

| Visibility | Member |
|------------|--------|
| `-` | `id` |
| `+` | `equals(other : Object)` |
| `+` | `hashCode()` |
| `+` | `toString()` |

#### `Fragment` (record)

| Visibility | Member |
|------------|--------|
| `-` | `start` |
| `-` | `end` |

### `models.regex` — Syntax tree

| Class | Attributes | Methods |
|-------|------------|---------|
| `RegexNode` (abstract base) | — | `+buildNFA(nfa : NFA)` |
| `SymbolNode` | `-symbol` | `+isAlphabetSymbol(c : char)` (static), `+buildNFA(nfa : NFA)` |
| `EpsilonNode` | — | `+buildNFA(nfa : NFA)` |
| `UnionNode` | `-left`, `-right` | `+buildNFA(nfa : NFA)` |
| `ConcatenationNode` | `-left`, `-right` | `+buildNFA(nfa : NFA)` |
| `KleeneNode` | `-child` | `+buildNFA(nfa : NFA)` |

### `controllers` — Conversion algorithms

#### `Lexer`

| Visibility | Member |
|------------|--------|
| `-` | `regex` |
| `+` | `tokenize()` |
| `-` | `insertConcatenation(tokens : List<Token>)` |

#### `Parser`

| Visibility | Member |
|------------|--------|
| `-` | `tokens` |
| `+` | `parse()` |
| `-` | `checkSyntax()` |
| `+` | `toPostfix()` |
| `-` | `buildTree(postfix : List<Token>)` |
| `-` | `precedence(type : TokenType)` |

#### `Token` (record)

| Visibility | Member |
|------------|--------|
| `-` | `type` |
| `-` | `value` |
| `-` | `position` |

#### `TokenType` «enumeration»

Values: `SYMBOL`, `EPSILON`, `UNION`, `CONCAT`, `KLEENE`, `LEFT_PAREN`, `RIGHT_PAREN`.

#### `Converter` «interface»

| Visibility | Member |
|------------|--------|
| `+` | `convert(regex : String)` |

#### `RegexConverter`

| Visibility | Member |
|------------|--------|
| `-` | `thompson` |
| `-` | `subsets` |
| `-` | `minimizer` |
| `+` | `convert(regex : String)` |

#### `ThompsonConverter`

| Visibility | Member |
|------------|--------|
| `+` | `build(root : RegexNode)` |

#### `SubsetConstructor`

| Visibility | Member |
|------------|--------|
| `+` | `determinize(nfa : NFA)` |

#### `Minimizer`

| Visibility | Member |
|------------|--------|
| `+` | `minimize(dfa : DFA)` |
| `-` | `markDistinguishablePairs(next : int[][], accepting : boolean[])` (static) |
| `-` | `leadToMarkedPair(p : int, q : int, next : int[][], marked : boolean[][])` (static) |
| `-` | `groupEquivalentStates(distinguishable : boolean[][])` (static) |

#### `ConversionResult` (record)

| Visibility | Member |
|------------|--------|
| `-` | `regex` |
| `-` | `nfa` |
| `-` | `dfa` |
| `-` | `minimalDfa` |
| `+` | `ofMinimal(regex : String, minimalDfa : DFA)` (static) |
| `+` | `hasPipeline()` |

#### `SimulationTrace` (record)

| Visibility | Member |
|------------|--------|
| `-` | `input` |
| `-` | `path` |
| `-` | `accepted` |
| `-` | `stuckAt` |
| `+` | `run(dfa : DFA, input : String)` (static) |

### `persistence` — Saving and loading files

#### `Repository<T>` «interface»

| Visibility | Member |
|------------|--------|
| `+` | `save(item : T, file : File)` |
| `+` | `load(file : File)` |

#### `JsonRepository`

| Visibility | Member |
|------------|--------|
| `-` | `gson` |
| `+` | `save(result : ConversionResult, file : File)` |
| `+` | `load(file : File)` |

#### `RegexFileReader`

| Visibility | Member |
|------------|--------|
| `+` | `readRegex(file : File)` (static) |

### `exceptions` — Custom program errors

| Class | Attributes |
|-------|------------|
| `RegexSyntaxException` | `-errorType`, `-position` |
| `FileFormatException` | — |
| `AutomatonException` | — |
| `InvalidAlphabetException` | — |

### `views` — Graphical user interface

#### `MainWindow`

| Visibility | Member |
|------------|--------|
| `-` | `converter` |
| `-` | `repository` |
| `-` | `current` |
| `-` | `onConvert()` |
| `-` | `onTestString(input : String)` |
| `-` | `onSave()` |
| `-` | `onOpenConversion()` |

#### `SyntaxMenu`

| Visibility | Member |
|------------|--------|
| `-` | `target` |
| `+` | `insert(text : String)` |

#### `TransitionTableModel` (`views.table`)

| Visibility | Member |
|------------|--------|
| `-` | `dfa` |
| `+` | `setDfa(dfa : DFA)` |
| `+` | `getValueAt(row : int, column : int)` |

#### `AutomatonPanel` (`views.automaton`)

| Visibility | Member |
|------------|--------|
| `+` | `setDfa(dfa : DFA)` |
| `+` | `setActiveState(state : State)` |

The other view classes (`Main`, `MainMenuBar`, `StatusBar`, `StringTestPanel`, `SimulationPlayer`, `SectionPanel`, `FileDialogs`, `Theme`, `AutomatonLayout`, `TransitionTable`) are helpers of `MainWindow`.

## 2. UML diagrams

- [`UML.md`](UML.md) — class diagram, by package.
- [`diagramas/`](diagramas/README.md) — flowcharts of every algorithm and model method, with an explanation of each one.

## 3. Inheritance, polymorphism, and interfaces

### 3.1 Inheritance

- **`Automaton`** is the base class for finite automata. Two types inherit from it: the non-deterministic finite automaton (**`NFA`**) and the deterministic finite automaton (**`DFA`**). Both share the states, the alphabet, the initial state, the accepting states and `newState()`; each one defines its own transitions.
- **`RegexNode`** represents a part of the regular expression. Five node types inherit from it: symbol, empty string, union, concatenation, and Kleene star.
- **Exceptions:** the four custom exceptions extend Java's `RuntimeException`, so model methods don't need `throws` clauses and the UI catches the ones it needs to report.
- **GUI:** the main window, the syntax menu, the diagram panel and the table model extend Swing components (`JFrame`, `JMenu`, `JPanel`, and `AbstractTableModel`).

### 3.2 Polymorphism

- **NFA construction:** every regex node exposes `buildNFA()`, but each node type builds its share of the automaton differently. `ThompsonConverter` calls it on the root, and each node calls it on its children without needing to know which concrete node it is dealing with.
- **String evaluation:** both `NFA` and `DFA` expose `accepts()`, but each one evaluates the string in its own way — the NFA can be in several states at once, the DFA only in one.

### 3.3 Interfaces

- **`Simulable`** — defines the ability to evaluate a string. Implemented by the automata.
- **`Converter`** — defines the operation of converting a regular expression into an automaton. `MainWindow` depends only on this interface; `views.Main` passes it a `RegexConverter`.
- **`Repository<T>`** — defines how an object is saved to and loaded from a file; `JsonRepository` implements it for `ConversionResult` over JSON.
