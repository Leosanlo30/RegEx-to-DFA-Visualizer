package controllers;

public record Token(TokenType type, char value, int position) {

    boolean endsOperand() {
        return type == TokenType.SYMBOL || type == TokenType.EPSILON
                || type == TokenType.KLEENE || type == TokenType.RIGHT_PAREN;
    }

    boolean startsOperand() {
        return type == TokenType.SYMBOL || type == TokenType.EPSILON || type == TokenType.LEFT_PAREN;
    }
}
