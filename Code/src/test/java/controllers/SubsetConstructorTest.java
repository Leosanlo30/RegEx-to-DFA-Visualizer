package controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import models.Automaton.DFA;
import models.Automaton.NFA;
import models.Automaton.State;
import org.junit.jupiter.api.Test;

class SubsetConstructorTest {

    private static DFA determinize(String regex) {
        NFA nfa = new ThompsonConverter().build(new Parser(new Lexer(regex).tokenize()).parse());
        return new SubsetConstructor().determinize(nfa);
    }

    @Test
    void determinize_classicExample_givesFiveStates() {
        // El ejemplo del libro del Dragón: A, B, C, D, E (A y C son equivalentes, por eso aún no es mínimo)
        DFA dfa = determinize("(a|b)*abb");

        assertEquals(5, dfa.getStates().size());
        assertEquals(1, dfa.getFinal_states().size());
        assertTrue(dfa.accepts("abb"));
        assertTrue(dfa.accepts("bbabb"));
        assertFalse(dfa.accepts("ab"));
    }

    @Test
    void determinize_startsAtQ0() {
        assertEquals(new State(0), determinize("a*b").getInitial_state());
    }

    @Test
    void determinize_leavesMissingTransitionsEmpty() {
        // "ab": desde q0 no hay transición con 'b' (no se crea el estado del conjunto vacío)
        DFA dfa = determinize("ab");

        assertNull(dfa.transition(dfa.getInitial_state(), 'b'));
        assertEquals(3, dfa.getStates().size());
    }

    @Test
    void determinize_initialIsFinalWhenTheEmptyStringIsAccepted() {
        DFA dfa = determinize("a*");

        assertTrue(dfa.isFinal(dfa.getInitial_state()));
    }
}
