# 7. Métodos del modelo de autómatas

Métodos de `State`, `Automaton`, `NFA` y `DFA` según [UML.md](../UML.md).
Los demás métodos de estas clases están en otros diagramas:

- Creación de un `Automaton`, `hasState` y `newState`: [08-modelo-faltantes.md](08-modelo-faltantes.md)
- `NFA.epsilonClosure` y `NFA.move`: [04-subconjuntos.md](04-subconjuntos.md)
- `accepts` de `NFA` y `DFA`: [06-simulacion-dfa.md](06-simulacion-dfa.md)

## 7.1 `State.equals(other)` y `hashCode()`

```mermaid
flowchart TD
    A([Inicio equals]) --> C{¿other es un State?<br/>null no lo es}
    C -- No --> F[/Retornar false/]
    C -- Sí --> D{¿other.id = this.id?}
    D -- Sí --> T[/Retornar true/]
    D -- No --> F
    T --> Z([Fin])
    F --> Z
```

`hashCode()` retorna `Integer.hashCode(id)`. Es obligatorio sobrescribir los dos para que `State` funcione en `Set` y `Map`.

## 7.2 `Automaton.addState(state)`

```mermaid
flowchart TD
    A([Inicio]) --> B{¿state es null?}
    B -- Sí --> ERR[/Lanzar AutomatonException/]
    B -- No --> C[agregar state a states]
    C --> D[nextId ← el mayor entre nextId y state.id + 1]
    D --> Z([Fin])
    ERR --> Z
```

## 7.3 `Automaton.markFinal(state)`

```mermaid
flowchart TD
    A([Inicio]) --> B{¿states contiene state?}
    B -- No --> ERR[/Lanzar AutomatonException/]
    B -- Sí --> C[agregar state a finalStates]
    C --> Z([Fin])
    ERR --> Z
```

## 7.4 `Automaton.isFinal(state)`

```mermaid
flowchart TD
    A([Inicio]) --> B{¿finalStates contiene state?}
    B -- Sí --> T[/Retornar true/]
    B -- No --> F[/Retornar false/]
    T --> Z([Fin])
    F --> Z
```

---

## 7.5 `newState()`

En el código, `newState()` vive en `Automaton` (lo usan los `RegexNode` al construir el AFN, `SubsetConstructor` y `Minimizer`). Su diagrama está en [08-modelo-faltantes.md §8.2](08-modelo-faltantes.md#82-automatonnewstate).

## 7.6 `NFA.addTransition(from, symbol, to)`

`delta: Map<State, Map<Character, Set<State>>>` — un mismo símbolo puede ir a varios estados.

```mermaid
flowchart TD
    A([Inicio]) --> B{¿states contiene from y to?}
    B -- No --> ERR[/Lanzar AutomatonException/]
    B -- Sí --> C{¿delta tiene from?}
    C -- No --> D[delta from ← nuevo Map]
    C -- Sí --> E
    D --> E{¿delta from tiene symbol?}
    E -- No --> F[delta from, symbol ← nuevo Set]
    E -- Sí --> G
    F --> G[agregar to a delta from, symbol]
    G --> H{¿symbol ≠ EPSILON?}
    H -- Sí --> I[agregar symbol a alphabet]
    H -- No --> Z([Fin])
    I --> Z
    ERR --> Z
```

---

## 7.7 `DFA.addTransition(from, symbol, to)`

`delta: Map<State, Map<Character, State>>` — cada símbolo va a **un solo** estado.

```mermaid
flowchart TD
    A([Inicio]) --> B{¿states contiene from y to?}
    B -- No --> ERR[/Lanzar AutomatonException/]
    B -- Sí --> EPS{¿symbol es ε?}
    EPS -- Sí --> ERR3[/Lanzar AutomatonException:<br/>un DFA no admite transiciones ε/]
    EPS -- No --> E{"¿transition from, symbol ya tiene<br/>un destino ≠ to?"}
    E -- Sí --> ERR2[/Lanzar AutomatonException:<br/>dejaría de ser determinista/]
    E -- No --> F[delta from, symbol ← to<br/>agregar symbol a alphabet]
    F --> Z([Fin])
    ERR --> Z
    ERR2 --> Z
    ERR3 --> Z
```

## 7.8 `DFA.transition(from, symbol)`

```mermaid
flowchart TD
    A([Inicio]) --> B{¿delta tiene from Y<br/>delta from tiene symbol?}
    B -- Sí --> C[/Retornar delta from, symbol/]
    B -- No --> D[/Retornar null/]
    C --> Z([Fin])
    D --> Z
```
