package models.regex;

import exceptions.AutomatonException;
import models.automaton.Fragment;
import models.automaton.NFA;
import models.automaton.State;

public class KleeneNode extends RegexNode {

    private final RegexNode child;

    public KleeneNode(RegexNode child) {
        if (child == null) throw new AutomatonException("La estrella de Kleene necesita un operando");
        this.child = child;
    }

    public RegexNode getChild() {
        return child;
    }

    @Override
    public Fragment buildNFA(NFA nfa) {
        Fragment a = child.buildNFA(nfa);
        State start = nfa.newState();
        State end = nfa.newState();
        nfa.addTransition(start, NFA.EPSILON, a.start());
        nfa.addTransition(start, NFA.EPSILON, end);
        nfa.addTransition(a.end(), NFA.EPSILON, a.start());
        nfa.addTransition(a.end(), NFA.EPSILON, end);
        return new Fragment(start, end);
    }
}
