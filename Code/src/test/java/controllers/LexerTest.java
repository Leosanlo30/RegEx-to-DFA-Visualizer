package controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import controllers.Exceptions.RegexSyntaxException;
import java.util.List;
import org.junit.jupiter.api.Test;

class LexerTest {

    // Escribe los tokens como texto para comparar fácil: CONCAT sale como '·'
    private static String tokens(String regex) {
        StringBuilder text = new StringBuilder();
        for (Token t : new Lexer(regex).tokenize()) text.append(t.value());
        return text.toString();
    }

    @Test
    void tokenize_insertsImplicitConcatenation() {
        assertEquals("(a|b)*·a·b·b", tokens("(a|b)*abb"));
        assertEquals("a*·b", tokens("a*b"));
        assertEquals("(a)·(b)", tokens("(a)(b)"));
        assertEquals("a·ε", tokens("aε"));
    }

    @Test
    void tokenize_ignoresSpacesButKeepsOriginalPositions() {
        List<Token> result = new Lexer("a | b").tokenize();

        assertEquals(List.of(
                new Token(TokenType.SYMBOL, 'a', 0),
                new Token(TokenType.UNION, '|', 2),
                new Token(TokenType.SYMBOL, 'b', 4)), result);
    }

    @Test
    void tokenize_recognizesEveryTokenType() {
        List<TokenType> types = new Lexer("(aε)*|1").tokenize().stream().map(Token::type).toList();

        assertEquals(List.of(TokenType.LEFT_PAREN, TokenType.SYMBOL, TokenType.CONCAT, TokenType.EPSILON,
                TokenType.RIGHT_PAREN, TokenType.KLEENE, TokenType.UNION, TokenType.SYMBOL), types);
    }

    @Test
    void tokenize_invalidSymbol_reportsItsPosition() {
        RegexSyntaxException ex = assertThrows(RegexSyntaxException.class, () -> new Lexer("ab+c").tokenize());

        assertEquals(2, ex.getPosition());
        assertEquals("Símbolo no válido", ex.getErrortype());
    }

    @Test
    void tokenize_rejectsLettersOutsideTheAlphabet() {
        assertThrows(RegexSyntaxException.class, () -> new Lexer("añ").tokenize());
    }
}
