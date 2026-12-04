package controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import models.automaton.NFA;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ThompsonConverterTest {

    private static NFA build(String regex) {
        return new ThompsonConverter().build(new Parser(new Lexer(regex).tokenize()).parse());
    }

    @ParameterizedTest
    @CsvSource({"a, 2", "ε, 2", "ab, 4", "a|b, 6", "a*, 4", "(a|b)*abb, 14"})
    void build_createsTheExpectedNumberOfStates(String regex, int states) {
        assertEquals(states, build(regex).getStates().size());
    }

    @Test
    void build_hasOneInitialAndOneFinalState() {
        NFA nfa = build("(a|b)*abb");

        assertEquals(1, nfa.getFinalStates().size());
        assertFalse(nfa.isFinal(nfa.getInitialState()));
        assertEquals(Set.of('a', 'b'), nfa.getAlphabet());
    }

    @Test
    void build_acceptsTheLanguageOfTheRegex() {
        NFA nfa = build("(a|b)*abb");

        assertTrue(nfa.accepts("abb"));
        assertTrue(nfa.accepts("aababb"));
        assertFalse(nfa.accepts(""));
        assertFalse(nfa.accepts("abba"));
    }

    @Test
    void build_epsilonAcceptsOnlyTheEmptyString() {
        NFA nfa = build("ε");

        assertTrue(nfa.accepts(""));
        assertTrue(nfa.getAlphabet().isEmpty());
    }
}
