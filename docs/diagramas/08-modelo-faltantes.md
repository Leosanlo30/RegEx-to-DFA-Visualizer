# 8. Métodos del modelo que faltaban

Constructores y métodos auxiliares de `Automaton`, `Fragment`, `State` y los nodos del árbol (`RegexNode`).
Son los que necesita Thompson ([03-thompson.md](03-thompson.md)) para funcionar y que todavía no tenían diagrama.

---

## 8.1 Creación de un `Automaton`

`Automaton` no tiene constructor propio: sus atributos se inicializan al declararse. Así empiezan los autómatas
que crean `ThompsonConverter`, `SubsetConstructor` y `Minimizer` con `new NFA()` o `new DFA()`.

```mermaid
flowchart TD
    A([Inicio]) --> B[states ← new HashSet<br/>finalStates ← new HashSet<br/>alphabet ← new HashSet]
    B --> C[initialState ← null<br/>nextId ← 0]
    C --> Z([Fin])
```

## 8.2 `Automaton.newState()`

```mermaid
flowchart TD
    A([Inicio]) --> B[state ← new State nextId]
    B --> D[addState state<br/>que sube nextId a state.id + 1]
    D --> E[/Retornar state/]
    E --> Z([Fin])
```

## 8.3 `Automaton.hasState(state)`

```mermaid
flowchart TD
    A([Inicio]) --> B{¿states contiene state?}
    B -- Sí --> T[/Retornar true/]
    B -- No --> F[/Retornar false/]
    T --> Z([Fin])
    F --> Z
```

---

## 8.4 `Fragment(start, end)`

```mermaid
flowchart TD
    A([Inicio]) --> B{¿start o end es null?}
    B -- Sí --> ERR[/Lanzar AutomatonException/]
    B -- No --> C[this.start ← start<br/>this.end ← end]
    C --> Z([Fin])
    ERR --> Z
```

`Fragment` es un `record`: Java genera `start()` y `end()`, que solo retornan el atributo, y la validación de arriba va en su constructor compacto. No hay setters: un fragmento no cambia después de creado.

## 8.5 `State.toString()`

```mermaid
flowchart TD
    A([Inicio]) --> B[/"Retornar 'q' + id"/]
    B --> Z([Fin])
```

Lo usan `TransitionTableModel` y `AutomatonPanel` para mostrar `q0`, `q1`, …

---

## 8.6 Constructores de los nodos del árbol

`EpsilonNode()` no tiene atributos, así que su constructor está vacío.

### `SymbolNode(symbol)`

```mermaid
flowchart TD
    A([Inicio]) --> B{¿isAlphabetSymbol symbol?<br/>letra sin acento o dígito}
    B -- No --> ERR[/Lanzar InvalidAlphabetException/]
    B -- Sí --> C[this.symbol ← symbol]
    C --> Z([Fin])
    ERR --> Z
```

### `UnionNode(left, right)` y `ConcatenationNode(left, right)`

```mermaid
flowchart TD
    A([Inicio]) --> B{¿left o right es null?}
    B -- Sí --> ERR[/Lanzar AutomatonException/]
    B -- No --> C[this.left ← left<br/>this.right ← right]
    C --> Z([Fin])
    ERR --> Z
```

### `KleeneNode(child)`

```mermaid
flowchart TD
    A([Inicio]) --> B{¿child es null?}
    B -- Sí --> ERR[/Lanzar AutomatonException/]
    B -- No --> C[this.child ← child]
    C --> Z([Fin])
    ERR --> Z
```

### Ejemplo: árbol de `(a|b)*abb`

Así queda el árbol que `Parser.buildTree` arma con estos constructores (concatenación asociativa por la izquierda):

```mermaid
flowchart TD
    C3["ConcatenationNode"] --> C2["ConcatenationNode"]
    C3 --> B2["SymbolNode 'b'"]
    C2 --> C1["ConcatenationNode"]
    C2 --> B1["SymbolNode 'b'"]
    C1 --> K["KleeneNode"]
    C1 --> A2["SymbolNode 'a'"]
    K --> U["UnionNode"]
    U --> A1["SymbolNode 'a'"]
    U --> B0["SymbolNode 'b'"]
```
