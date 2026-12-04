package controllers;

import exceptions.RegexSyntaxException;
import java.util.ArrayList;
import java.util.List;
import models.automaton.NFA;
import models.regex.SymbolNode;

public class Lexer {

    private static final char CONCAT_SYMBOL = '·';

    private final String regex;

    public Lexer(String regex) {
        this.regex = regex;
    }

    public List<Token> tokenize() {
        List<Token> tokens = new ArrayList<>();
        for (int i = 0; i < regex.length(); i++) {
            char c = regex.charAt(i);
            if (c != ' ') tokens.add(new Token(typeOf(c, i), c, i));
        }
        return insertConcatenation(tokens);
    }

    private static TokenType typeOf(char c, int position) {
        if (c == NFA.EPSILON) return TokenType.EPSILON;
        if (SymbolNode.isAlphabetSymbol(c)) return TokenType.SYMBOL;
        return switch (c) {
            case '|' -> TokenType.UNION;
            case '*' -> TokenType.KLEENE;
            case '(' -> TokenType.LEFT_PAREN;
            case ')' -> TokenType.RIGHT_PAREN;
            default -> throw new RegexSyntaxException(
                    "'" + c + "' no es un símbolo válido. Usa letras, dígitos u operadores.",
                    "Símbolo no válido", position);
        };
    }

    private static List<Token> insertConcatenation(List<Token> tokens) {
        List<Token> result = new ArrayList<>();
        Token previous = null;
        for (Token token : tokens) {
            if (previous != null && previous.endsOperand() && token.startsOperand()) {
                result.add(new Token(TokenType.CONCAT, CONCAT_SYMBOL, token.position()));
            }
            result.add(token);
            previous = token;
        }
        return result;
    }
}
