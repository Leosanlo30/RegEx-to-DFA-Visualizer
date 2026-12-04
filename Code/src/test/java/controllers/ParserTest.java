package controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import controllers.Exceptions.RegexSyntaxException;
import models.Regex.ConcatenationNode;
import models.Regex.KleeneNode;
import models.Regex.RegexNode;
import models.Regex.SymbolNode;
import models.Regex.UnionNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ParserTest {

    private static Parser parser(String regex) {
        return new Parser(new Lexer(regex).tokenize());
    }

    private static String postfix(String regex) {
        StringBuilder text = new StringBuilder();
        for (Token t : parser(regex).toPostfix()) text.append(t.value());
        return text.toString();
    }

    @Test
    void toPostfix_respectsPrecedenceAndGroups() {
        assertEquals("ab|*a·b·b·", postfix("(a|b)*abb"));
        assertEquals("ab·c|", postfix("ab|c"));
        assertEquals("abc|·", postfix("a(b|c)"));
        assertEquals("ab*·", postfix("ab*"));
    }

    @Test
    void parse_starBindsTighterThanConcatenationAndUnion() {
        // a|bc*  =  a | (b · (c*))
        RegexNode root = parser("a|bc*").parse();

        UnionNode union = assertInstanceOf(UnionNode.class, root);
        assertInstanceOf(SymbolNode.class, union.getLeft());
        ConcatenationNode concat = assertInstanceOf(ConcatenationNode.class, union.getRight());
        assertInstanceOf(SymbolNode.class, concat.getLeft());
        assertInstanceOf(KleeneNode.class, concat.getRight());
    }

    @Test
    void parse_operatorsAreLeftAssociative() {
        // abc  =  (a · b) · c
        ConcatenationNode root = assertInstanceOf(ConcatenationNode.class, parser("abc").parse());

        assertInstanceOf(ConcatenationNode.class, root.getLeft());
        assertEquals('c', assertInstanceOf(SymbolNode.class, root.getRight()).getSymbol());
    }

    @ParameterizedTest
    @CsvSource({
            "'(a|b*abb', 0, Paréntesis sin cerrar",
            "'((a)', 0, Paréntesis sin cerrar",
            "'a)', 1, Paréntesis sin abrir",
            "'()', 1, Grupo vacío",
            "'*a', 0, Operando faltante",
            "'a||b', 2, Operando faltante",
            "'a|', 1, Operando faltante",
            "'(a|)', 3, Operando faltante",
            "'(|a)', 1, Operando faltante",
            "'(*)', 1, Operando faltante",
            "'|a', 0, Operando faltante",
            "'', 0, Expresión vacía",
            "'   ', 0, Expresión vacía"
    })
    void parse_invalidRegex_reportsTypeAndPosition(String regex, int position, String type) {
        RegexSyntaxException ex = assertThrows(RegexSyntaxException.class, () -> parser(regex).parse());

        assertEquals(position, ex.getPosition());
        assertEquals(type, ex.getErrortype());
    }

    @Test
    void parse_acceptsEpsilonNestedGroupsAndRepeatedStars() {
        parser("((a|ε)b)*").parse();
        parser("a**").parse();
        parser("ε").parse();
    }
}
