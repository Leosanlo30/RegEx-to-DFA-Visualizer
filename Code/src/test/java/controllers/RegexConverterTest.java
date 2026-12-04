package controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import controllers.Exceptions.RegexSyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import models.Automaton.DFA;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class RegexConverterTest {

    private final RegexConverter converter = new RegexConverter();

    // Número de estados del AFD mínimo (sin estado sumidero)
    @ParameterizedTest
    @CsvSource({
            "'(a|b)*abb', 4",
            "'a*b', 2",
            "'(ab)*', 2",
            "'(0|1)*1', 2",
            "'a|b', 2",
            "'(a|b)*', 1",
            "'ε', 1",
            "'abc', 4",
            "'a*|b*', 3",
            "'(a|ε)b', 3"
    })
    void convert_givesTheMinimalNumberOfStates(String regex, int states) {
        assertEquals(states, converter.convert(regex).minimalDfa().getStates().size());
    }

    // Compara los tres autómatas contra java.util.regex con todas las cadenas de hasta 6 símbolos
    @ParameterizedTest
    @ValueSource(strings = {
            "(a|b)*abb", "a*b", "(ab)*", "(0|1)*1", "a|b", "ε", "(a|ε)b", "(a*)*", "((a|b)(a|b))*",
            "(a*b*)*a", "a(b|c)*d", "(ab|ba)*|c", "(a|b)*a(a|b)(a|b)", "x(εy|z*)*"
    })
    void convert_allAutomataAcceptTheSameLanguageAsTheRegex(String regex) {
        ConversionResult result = converter.convert(regex);
        Pattern expected = Pattern.compile(regex.replace("ε", "()"));

        for (String input : allStrings(symbolsOf(regex), 6)) {
            boolean accepted = expected.matcher(input).matches();
            String message = regex + " con \"" + input + "\"";
            assertEquals(accepted, result.nfa().accepts(input), "AFN: " + message);
            assertEquals(accepted, result.dfa().accepts(input), "AFD: " + message);
            assertEquals(accepted, result.minimalDfa().accepts(input), "AFD mínimo: " + message);
        }
    }

    @Test
    void convert_keepsEveryStepOfThePipeline() {
        ConversionResult result = converter.convert("(a|b)*abb");

        assertTrue(result.hasPipeline());
        assertEquals("(a|b)*abb", result.regex());
        assertEquals(14, result.nfa().getStates().size());
        assertEquals(5, result.dfa().getStates().size());
        assertEquals(4, result.minimalDfa().getStates().size());
    }

    @Test
    void convert_invalidRegex_throwsSyntaxError() {
        RegexSyntaxException ex = assertThrows(RegexSyntaxException.class, () -> converter.convert("(a|b*abb"));

        assertEquals("Paréntesis sin cerrar", ex.getErrortype());
    }

    @Test
    void convert_returnsANewDfaEachTime() {
        DFA first = converter.convert("a*b").minimalDfa();
        DFA second = converter.convert("a*b").minimalDfa();

        assertTrue(first != second);
    }

    private static List<Character> symbolsOf(String regex) {
        List<Character> symbols = new ArrayList<>();
        for (char c : regex.toCharArray()) {
            if (Lexer.isAlphabetSymbol(c) && !symbols.contains(c)) symbols.add(c);
        }
        if (symbols.isEmpty()) symbols.add('a'); // para probar que "ε" rechaza todo lo demás
        return symbols;
    }

    private static List<String> allStrings(List<Character> symbols, int maxLength) {
        List<String> all = new ArrayList<>(List.of(""));
        List<String> previous = List.of("");
        for (int length = 1; length <= maxLength; length++) {
            List<String> current = new ArrayList<>();
            for (String prefix : previous) {
                for (char c : symbols) current.add(prefix + c);
            }
            all.addAll(current);
            previous = current;
        }
        return all;
    }
}
