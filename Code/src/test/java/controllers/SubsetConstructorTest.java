package controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import models.automaton.DFA;
import models.automaton.NFA;
import models.automaton.State;
import org.junit.jupiter.api.Test;

class SubsetConstructorTest {

    private static DFA determinize(String regex) {
        NFA nfa = new ThompsonConverter().build(new Parser(new Lexer(regex).tokenize()).parse());
        return new SubsetConstructor().determinize(nfa);
    }

    @Test
    void determinize_classicExample_givesFiveStates() {
        DFA dfa = determinize("(a|b)*abb");

        assertEquals(5, dfa.getStates().size());
        assertEquals(1, dfa.getFinalStates().size());
        assertTrue(dfa.accepts("abb"));
        assertTrue(dfa.accepts("bbabb"));
        assertFalse(dfa.accepts("ab"));
    }

    @Test
    void determinize_startsAtQ0() {
        assertEquals(new State(0), determinize("a*b").getInitialState());
    }

    @Test
    void determinize_leavesMissingTransitionsEmpty() {
        DFA dfa = determinize("ab");

        assertNull(dfa.transition(dfa.getInitialState(), 'b'));
        assertEquals(3, dfa.getStates().size());
    }

    @Test
    void determinize_initialIsFinalWhenTheEmptyStringIsAccepted() {
        DFA dfa = determinize("a*");

        assertTrue(dfa.isFinal(dfa.getInitialState()));
    }
}
