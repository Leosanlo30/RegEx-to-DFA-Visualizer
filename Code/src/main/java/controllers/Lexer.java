package controllers;

import controllers.Exceptions.RegexSyntaxException;
import java.util.ArrayList;
import java.util.List;
import models.Automaton.NFA;

// Análisis léxico: convierte el texto de la ER en tokens e inserta la concatenación implícita.
// Ejemplo: "(a|b)*abb"  →  ( a | b ) * · a · b · b

public class Lexer {

    private final String regex;

    public Lexer(String regex) {
        this.regex = regex == null ? "" : regex;
    }

    public List<Token> tokenize() {
        List<Token> tokens = new ArrayList<>();
        for (int i = 0; i < regex.length(); i++) {
            char c = regex.charAt(i);
            if (c == ' ') continue; // los espacios se ignoran
            tokens.add(new Token(typeOf(c, i), c, i));
        }
        return insertConcatenation(tokens);
    }

    private static TokenType typeOf(char c, int position) {
        if (c == NFA.EPSILON) return TokenType.EPSILON; // va antes que la letra: 'ε' también es letra en Java
        if (isAlphabetSymbol(c)) return TokenType.SYMBOL;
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

    // Alfabeto del proyecto: letras sin acento y dígitos
    static boolean isAlphabetSymbol(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9');
    }

    // Pone un CONCAT entre dos tokens cuando el anterior termina un operando y el siguiente empieza otro
    private List<Token> insertConcatenation(List<Token> tokens) {
        List<Token> result = new ArrayList<>();
        Token previous = null;
        for (Token t : tokens) {
            if (previous != null && previous.endsOperand() && t.startsOperand()) {
                result.add(new Token(TokenType.CONCAT, '·', t.position()));
            }
            result.add(t);
            previous = t;
        }
        return result;
    }
}
