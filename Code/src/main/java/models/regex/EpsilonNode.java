package models.regex;

import models.automaton.Fragment;
import models.automaton.NFA;
import models.automaton.State;

public class EpsilonNode extends RegexNode {

    @Override
    public Fragment buildNFA(NFA nfa) {
        State start = nfa.newState();
        State end = nfa.newState();
        nfa.addTransition(start, NFA.EPSILON, end);
        return new Fragment(start, end);
    }
}
