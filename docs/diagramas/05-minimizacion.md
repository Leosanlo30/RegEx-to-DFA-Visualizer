# 5. `Minimizer.minimize(dfa)` — tabla de pares distinguibles

Método de llenado de tabla (REQUIREMENTS: *distinguishable-pairs table*).
Dos estados `p, q` son **distinguibles** si alguna cadena lleva a uno a un estado final y al otro no.

El AFD que llega de `SubsetConstructor` es **parcial** (le faltan transiciones). Para no modificar ese AFD,
el minimizador trabaja con índices y agrega un estado **sumidero virtual**: toda transición que falta va a él,
y él va a sí mismo con todos los símbolos.

## 5.1 `minimize(dfa)`

```mermaid
flowchart TD
    A([Inicio]) --> B[n ← número de estados del dfa<br/>sumidero ← índice n]
    B --> C[next i, c ← índice de dfa.transition i, c<br/>o sumidero si es null<br/>next sumidero, c ← sumidero]
    C --> D[aceptacion i ← dfa.isFinal i<br/>el sumidero no es de aceptación]
    D --> E[marcada ← markDistinguishablePairs next, aceptacion]
    E --> F[clase ← groupEquivalentStates marcada]
    F --> G[/Retornar el DFA mínimo armado con las clases, ver 5.4/]
    G --> Z([Fin])
```

## 5.2 `markDistinguishablePairs(next, accepting)`

La tabla es simétrica: `marcada p, q` y `marcada q, p` siempre valen lo mismo, y un estado nunca está marcado consigo mismo.
La revisión de los símbolos de un par (pasos K, L y M) es `leadToMarkedPair(p, q, next, marked)`.

```mermaid
flowchart TD
    A([Inicio]) --> E[Para cada par p, q, incluido el sumidero:<br/>marcada p, q ← uno es final y el otro no]
    E --> F[cambio ← true]
    F --> G{¿cambio?}
    G -- No --> R[/Retornar marcada/]
    R --> Z([Fin])
    G -- Sí --> I[cambio ← false]
    I --> J{¿quedan pares p < q<br/>sin marcar?}
    J -- No --> G
    J -- Sí --> K{¿quedan símbolos c?}
    K -- No --> J
    K -- Sí --> L[p2 ← next p, c<br/>q2 ← next q, c]
    L --> M{¿marcada p2, q2?}
    M -- No --> K
    M -- Sí --> N[marcada p, q ← true<br/>marcada q, p ← true<br/>cambio ← true]
    N --> J
```

## 5.3 `groupEquivalentStates(distinguishable)`

Los pares **no marcados** son equivalentes y forman una **clase**: cada clase será un solo estado del DFA mínimo.

```mermaid
flowchart TD
    A([Inicio]) --> B[clase de cada estado ← -1<br/>clases ← 0]
    B --> C{¿quedan estados p?}
    C -- No --> R[/Retornar clase/]
    R --> Z([Fin])
    C -- Sí --> D{¿p ya tiene clase?}
    D -- Sí --> C
    D -- No --> E[Para cada q ≥ p que no está marcado con p:<br/>clase q ← clases]
    E --> F[clases ← clases + 1]
    F --> C
```

## 5.4 Construcción del DFA mínimo (final de `minimize`)

La clase del sumidero agrupa los estados desde los que ya no se puede aceptar: esa clase no se dibuja.
Se recorre a lo ancho un estado de cada clase, empezando por el inicial, así el mínimo queda numerado `q0, q1, q2…`.
Basta con un estado por clase porque todos los de una misma clase van a las mismas clases.

```mermaid
flowchart TD
    A([Inicio]) --> C[minimo ← new DFA con el alfabeto de dfa<br/>q0 ← minimo.newState para la clase del inicial<br/>inicial de minimo ← q0<br/>pendientes ← cola con el estado inicial]
    C --> D{¿pendientes vacía?}
    D -- Sí --> R[/Retornar minimo/]
    R --> Z([Fin])
    D -- No --> E[p ← pendientes.desencolar<br/>desde ← estado de la clase de p]
    E --> F{¿p es final?}
    F -- Sí --> G[minimo.markFinal desde]
    F -- No --> H
    G --> H{¿quedan símbolos c?}
    H -- No --> D
    H -- Sí --> I[q ← next p, c]
    I --> J{¿q está en la clase<br/>del sumidero?}
    J -- Sí --> H
    J -- No --> L{¿la clase de q<br/>ya tiene estado?}
    L -- No --> M[minimo.newState para la clase de q<br/>pendientes.encolar q]
    M --> N
    L -- Sí --> N[minimo.addTransition<br/>desde, c, estado de la clase de q]
    N --> H
```

> Ejemplo: `(a|b)*abb` llega con 5 estados (A, B, C, D, E del libro del Dragón). A y C quedan sin marcar y se
> fusionan, así que el mínimo tiene 4 estados.
