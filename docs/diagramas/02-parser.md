# 2. `Parser` (shunting-yard → árbol)

El parser recibe los tokens del `Lexer`, revisa que formen una expresión válida, los pasa a **notación postfija** y con ella construye el árbol de `RegexNode`.

## 2.1 `parse()`

```mermaid
flowchart TD
    A([Inicio]) --> B[postfix ← toPostfix<br/>que primero llama a checkSyntax]
    B --> C[root ← buildTree postfix]
    C --> D[/Retornar root/]
    D --> Z([Fin])
```

## 2.2 `precedence(type)`

Precedencia (RF02): `*` > concatenación > `|`. `*` no necesita número porque nunca entra a la pila (ver 2.3).

```mermaid
flowchart TD
    A([Inicio]) --> B{¿type?}
    B -- CONCAT --> D[/Retornar 2/]
    B -- UNION --> E[/Retornar 1/]
    B -- otro --> F[/Retornar 0/]
    D --> Z([Fin])
    E --> Z
    F --> Z
```

## 2.3 `toPostfix()` — algoritmo shunting-yard

`*` es unario **postfijo**: ya está después de su operando, así que va directo a la salida.
Antes de empezar llama a `checkSyntax` (2.5), así que los paréntesis ya están balanceados y aquí no hay errores que revisar.

```mermaid
flowchart TD
    A([Inicio]) --> S[checkSyntax]
    S --> B[salida ← lista vacía<br/>pila ← pila vacía]
    B --> C{¿quedan tokens t?}
    C -- Sí --> D{¿t.type?}

    D -- SYMBOL, EPSILON o KLEENE --> E[agregar t a salida]
    E --> C

    D -- LEFT_PAREN --> F[pila.push t]
    F --> C

    D -- RIGHT_PAREN --> H{¿tope es LEFT_PAREN?}
    H -- No --> I[salida ← pila.pop]
    I --> H
    H -- Sí --> J[pila.pop, descartar]
    J --> C

    D -- UNION o CONCAT --> K{"¿pila no vacía Y tope ≠ LEFT_PAREN Y<br/>precedence tope ≥ precedence t?"}
    K -- Sí --> L[salida ← pila.pop]
    L --> K
    K -- No --> M[pila.push t]
    M --> C

    C -- No --> N{¿pila vacía?}
    N -- No --> P[salida ← pila.pop]
    P --> N
    N -- Sí --> R[/Retornar salida/]
    R --> Z([Fin])
```

Ejemplo: `( a | b ) * · a · b · b` → `a b | * a · b · b ·`

## 2.4 `buildTree(postfix)`

Como `toPostfix` ya revisó la sintaxis, la pila siempre tiene los operandos que necesita cada operador y al final queda un solo nodo.

```mermaid
flowchart TD
    A([Inicio]) --> B[pila ← pila vacía de RegexNode]
    B --> C{¿quedan tokens t en postfix?}
    C -- Sí --> D{¿t.type?}

    D -- SYMBOL --> E[pila.push new SymbolNode t.value]
    D -- EPSILON --> F[pila.push new EpsilonNode]
    E --> C
    F --> C

    D -- KLEENE --> H[hijo ← pila.pop<br/>pila.push new KleeneNode hijo]
    H --> C

    D -- UNION o CONCAT --> J[der ← pila.pop<br/>izq ← pila.pop]
    J --> K{¿UNION?}
    K -- Sí --> L[pila.push new UnionNode izq, der]
    K -- No --> M[pila.push new ConcatenationNode izq, der]
    L --> C
    M --> C

    C -- No --> R[/Retornar pila.pop/]
    R --> Z([Fin])
```

> Importante: primero se saca `der` y después `izq`, porque la pila invierte el orden.

## 2.5 `checkSyntax()`

Revisa los tokens **antes** de construir nada, para decir el tipo de error y su posición exacta.
Cada error es una `RegexSyntaxException` con el tipo y la posición del token donde se detectó.
La llama `toPostfix` al empezar, y por eso ni `toPostfix` ni `buildTree` necesitan revisar errores.

```mermaid
flowchart TD
    A([Inicio]) --> B{¿tokens vacío?}
    B -- Sí --> E0[/Expresión vacía, posición 0/]
    B -- No --> C[abiertos ← pila vacía<br/>prev ← null]
    C --> D{¿quedan tokens t?}
    D -- Sí --> T{¿t.type?}
    T -- LEFT_PAREN --> P[abiertos.push t]
    T -- RIGHT_PAREN --> R1{¿abiertos vacía?}
    R1 -- Sí --> E1[/Paréntesis sin abrir/]
    R1 -- No --> R2{¿prev es LEFT_PAREN?}
    R2 -- Sí --> E2[/Grupo vacío/]
    R2 -- No --> R3{¿prev es UNION?}
    R3 -- Sí --> E3[/Operando faltante:<br/>falta operando después de la unión/]
    R3 -- No --> R4[abiertos.pop]
    T -- KLEENE o UNION --> K{¿prev es null,<br/>LEFT_PAREN o UNION?}
    K -- Sí --> E4[/Operando faltante:<br/>no tiene a qué aplicarse/]
    K -- No --> N
    T -- otro --> N
    P --> N[prev ← t]
    R4 --> N
    N --> D
    D -- No --> F{¿prev es UNION?}
    F -- Sí --> E3
    F -- No --> G{¿abiertos vacía?}
    G -- No --> E5[/Paréntesis sin cerrar:<br/>posición del paréntesis que quedó abierto/]
    G -- Sí --> Z([Fin])
```

| Tipo de error | Ejemplo | Posición que se marca |
|---|---|---|
| Símbolo no válido (lo detecta el `Lexer`) | `a+b` | el símbolo |
| Expresión vacía | (nada) | 0 |
| Paréntesis sin abrir | `a)` | el `)` |
| Grupo vacío | `()` | el `)` |
| Operando faltante | `*a`, `a\|\|b`, `a\|`, `(a\|)` | el operador o el `)` |
| Paréntesis sin cerrar | `(a\|b*abb` | el `(` que no se cerró |
