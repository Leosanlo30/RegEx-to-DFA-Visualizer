# 0. Pipeline general

Flujo desde que el usuario presiona "Convertir" hasta que se muestra el DFA mínimo.
Clases según [UML.md](../UML.md).

## 0.1 `MainWindow.onConvert()`

```mermaid
flowchart TD
    A([Inicio]) --> B[/regex ← texto del campo de entrada/]
    B --> C[current ← converter.convert regex]
    C --> D{¿Se lanzó RegexSyntaxException?}
    D -- Sí --> E[/Mostrar mensaje de error<br/>con la posición del fallo/]
    D -- No --> F[AutomatonPanel.setDfa current.minimalDfa]
    F --> G[Actualizar TransitionTableModel<br/>con current.minimalDfa]
    G --> H[/Mostrar diagrama y tabla/]
    E --> Z([Fin])
    H --> Z
```

## 0.2 `RegexConverter.convert(regex)`

```mermaid
flowchart TD
    A([Inicio]) --> B[/Recibir regex/]
    B --> C[tokens ← new Lexer regex .tokenize]
    C --> D[root ← new Parser tokens .parse]
    D --> E[nfa ← thompson.build root]
    E --> F[dfa ← subsets.determinize nfa]
    F --> G[minimalDfa ← minimizer.minimize dfa]
    G --> H[result ← new ConversionResult<br/>regex, nfa, dfa, minimalDfa]
    H --> I[/Retornar result/]
    I --> Z([Fin])
```

> `Lexer` y `Parser` lanzan `RegexSyntaxException`; `convert` no la atrapa, la propaga a `MainWindow`.
