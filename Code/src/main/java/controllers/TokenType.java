package controllers;

// Tipos de token que reconoce el Lexer. CONCAT no se escribe: el Lexer lo inserta.

public enum TokenType {
    SYMBOL,
    EPSILON,
    UNION,
    CONCAT,
    KLEENE,
    LEFT_PAREN,
    RIGHT_PAREN
}
