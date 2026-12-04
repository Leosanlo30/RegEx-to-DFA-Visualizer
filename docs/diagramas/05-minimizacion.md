# 5. `Minimizer.minimize(dfa)` — tabla de pares distinguibles

Método de llenado de tabla (REQUIREMENTS: *distinguishable-pairs table*).
Dos estados `p, q` son **distinguibles** si alguna cadena lleva a uno a un estado final y al otro no.

El AFD que llega de `SubsetConstructor` es **parcial** (le faltan transiciones). En lugar de llamar a
`dfa.complete()`, que modificaría ese AFD, el minimizador trabaja con índices y agrega un estado
**sumidero virtual**: toda transición que falta va a él, y él va a sí mismo con todos los símbolos.

## 5.1 Llenado de la tabla

```mermaid
flowchart TD
    A([Inicio]) --> B[n ← número de estados del dfa<br/>sumidero ← índice n]
    B --> C[next i, c ← índice de dfa.transition i, c<br/>o sumidero si es null<br/>next sumidero, c ← sumidero]
    C --> D[marcada ← tabla de pares p, q<br/>con p ≠ q, incluido el sumidero]
    D --> E[Para cada par p, q:<br/>marcada p, q ← uno es final y el otro no]
    E --> F[cambio ← true]
    F --> G{¿cambio?}
    G -- No --> H([Ir a 5.2])
    G -- Sí --> I[cambio ← false]
    I --> J{¿quedan pares p, q<br/>sin marcar?}
    J -- No --> G
    J -- Sí --> K{¿quedan símbolos c?}
    K -- No --> J
    K -- Sí --> L[p2 ← next p, c<br/>q2 ← next q, c]
    L --> M{¿p2 ≠ q2 Y<br/>marcada p2, q2?}
    M -- No --> K
    M -- Sí --> N[marcada p, q ← true<br/>cambio ← true]
    N --> J
```

## 5.2 Construcción del DFA mínimo

Los pares **no marcados** son equivalentes y se fusionan en un solo estado (una **clase**).
La clase del sumidero agrupa los estados desde los que ya no se puede aceptar: esa clase no se dibuja.
Las clases se recorren a lo ancho desde la del estado inicial, así el mínimo queda numerado `q0, q1, q2…`.

```mermaid
flowchart TD
    A([Inicio]) --> B[Agrupar en clases los estados<br/>cuyos pares no están marcados]
    B --> C[minimo ← new DFA con el alfabeto de dfa<br/>q0 ← minimo.newState para la clase del inicial<br/>pendientes ← cola con esa clase]
    C --> D{¿pendientes vacía?}
    D -- Sí --> R[/Retornar minimo/]
    R --> Z([Fin])
    D -- No --> E[K ← pendientes.desencolar<br/>r ← un estado cualquiera de K]
    E --> F{¿r es final?}
    F -- Sí --> G[minimo.markFinals estado de K]
    F -- No --> H
    G --> H{¿quedan símbolos c?}
    H -- No --> D
    H -- Sí --> I[K2 ← clase de next r, c]
    I --> J{¿K2 es la clase<br/>del sumidero?}
    J -- Sí --> H
    J -- No --> L{¿K2 ya tiene estado?}
    L -- No --> M[minimo.newState para K2<br/>pendientes.encolar K2]
    M --> N
    L -- Sí --> N[minimo.addTransition<br/>estado de K, c, estado de K2]
    N --> H
```

> Ejemplo: `(a|b)*abb` llega con 5 estados (A, B, C, D, E del libro del Dragón). A y C quedan sin marcar y se
> fusionan, así que el mínimo tiene 4 estados.
