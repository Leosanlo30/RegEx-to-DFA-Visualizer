package controllers;

// Un token de la expresión: su tipo, el carácter que lo originó y su posición en el texto
// (la posición sirve para señalar dónde está un error).

public record Token(TokenType type, char value, int position) {

    // ¿Este token termina un operando? (a, ε, a*, (...) )
    boolean endsOperand() {
        return type == TokenType.SYMBOL || type == TokenType.EPSILON
                || type == TokenType.KLEENE || type == TokenType.RIGHT_PAREN;
    }

    // ¿Este token empieza un operando? (a, ε, ( )
    boolean startsOperand() {
        return type == TokenType.SYMBOL || type == TokenType.EPSILON || type == TokenType.LEFT_PAREN;
    }
}
