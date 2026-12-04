package controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import models.Automaton.DFA;
import models.Automaton.State;
import org.junit.jupiter.api.Test;

class MinimizerTest {

    private final Minimizer minimizer = new Minimizer();

    // Cada transición se escribe "origen símbolo destino", p. ej. "0a1"
    private static DFA dfa(int states, int[] finals, String... transitions) {
        DFA dfa = new DFA();
        for (int i = 0; i < states; i++) dfa.newState();
        dfa.setInitial_state(new State(0));
        for (int f : finals) dfa.markFinals(new State(f));
        for (String t : transitions) {
            dfa.addTransition(new State(t.charAt(0) - '0'), t.charAt(1), new State(t.charAt(2) - '0'));
        }
        return dfa;
    }

    // AFD de subconjuntos de (a|b)*abb del libro del Dragón: A=0, B=1, C=2, D=3, E=4
    private static DFA dragonBookDfa() {
        return dfa(5, new int[]{4},
                "0a1", "0b2", "1a1", "1b3", "2a1", "2b2", "3a1", "3b4", "4a1", "4b2");
    }

    @Test
    void minimize_mergesEquivalentStates() {
        DFA minimal = minimizer.minimize(dragonBookDfa());

        assertEquals(4, minimal.getStates().size());
        assertTrue(minimal.accepts("abb"));
        assertTrue(minimal.accepts("babb"));
        assertFalse(minimal.accepts("abab"));
    }

    @Test
    void minimize_numbersStatesFromTheInitialOne() {
        DFA minimal = minimizer.minimize(dragonBookDfa());

        State q0 = minimal.getInitial_state();
        assertEquals(new State(0), q0);
        assertEquals(new State(0), minimal.transition(q0, 'b'));
        assertEquals(new State(1), minimal.transition(q0, 'a'));
        assertEquals(new State(2), minimal.transition(new State(1), 'b'));
        assertEquals(new State(3), minimal.transition(new State(2), 'b'));
        assertEquals(java.util.Set.of(new State(3)), minimal.getFinal_states());
    }

    @Test
    void minimize_doesNotChangeTheOriginalDfa() {
        DFA original = dragonBookDfa();

        minimizer.minimize(original);

        assertEquals(5, original.getStates().size());
        assertEquals(new State(2), original.transition(new State(0), 'b'));
    }

    @Test
    void minimize_dropsTheSinkState() {
        // a*b con estado sumidero explícito (q2): el mínimo se queda con q0 y q1
        DFA withSink = dfa(3, new int[]{1}, "0a0", "0b1", "1a2", "1b2", "2a2", "2b2");

        DFA minimal = minimizer.minimize(withSink);

        assertEquals(2, minimal.getStates().size());
        assertNull(minimal.transition(new State(1), 'a'));
        assertTrue(minimal.accepts("aab"));
    }

    @Test
    void minimize_allFinalStatesCollapseIntoOne() {
        DFA allFinal = dfa(2, new int[]{0, 1}, "0a1", "0b0", "1a1", "1b0");

        DFA minimal = minimizer.minimize(allFinal);

        assertEquals(1, minimal.getStates().size());
        assertEquals(new State(0), minimal.transition(new State(0), 'a'));
        assertEquals(new State(0), minimal.transition(new State(0), 'b'));
    }

    @Test
    void minimize_keepsTheAlphabetForTheTable() {
        DFA minimal = minimizer.minimize(dragonBookDfa());

        assertEquals(java.util.Set.of('a', 'b'), minimal.getAlphabet());
    }
}
