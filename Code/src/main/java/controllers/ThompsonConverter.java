package controllers;

import models.Automaton.Fragment;
import models.Automaton.NFA;
import models.Regex.RegexNode;

// Construcción de Thompson: árbol de la ER → AFN con transiciones ε.
// Cada tipo de nodo sabe construir su parte (buildNFA); aquí solo se marca el inicio y el final.

public class ThompsonConverter {

    public NFA build(RegexNode root) {
        NFA nfa = new NFA();
        Fragment fragment = root.buildNFA(nfa);
        nfa.setInitial_state(fragment.getStart());
        nfa.markFinals(fragment.getEnd());
        return nfa;
    }
}
