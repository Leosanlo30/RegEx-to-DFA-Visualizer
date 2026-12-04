package controllers;

import models.automaton.Fragment;
import models.automaton.NFA;
import models.regex.RegexNode;

public class ThompsonConverter {

    public NFA build(RegexNode root) {
        NFA nfa = new NFA();
        Fragment fragment = root.buildNFA(nfa);
        nfa.setInitialState(fragment.start());
        nfa.markFinal(fragment.end());
        return nfa;
    }
}
