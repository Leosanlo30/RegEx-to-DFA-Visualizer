package models.regex;

import exceptions.AutomatonException;
import models.automaton.Fragment;
import models.automaton.NFA;
import models.automaton.State;

public class UnionNode extends RegexNode {

    private final RegexNode left;
    private final RegexNode right;

    public UnionNode(RegexNode left, RegexNode right) {
        if (left == null || right == null) throw new AutomatonException("La unión necesita dos operandos");
        this.left = left;
        this.right = right;
    }

    public RegexNode getLeft() {
        return left;
    }

    public RegexNode getRight() {
        return right;
    }

    @Override
    public Fragment buildNFA(NFA nfa) {
        Fragment a = left.buildNFA(nfa);
        Fragment b = right.buildNFA(nfa);
        State start = nfa.newState();
        State end = nfa.newState();
        nfa.addTransition(start, NFA.EPSILON, a.start());
        nfa.addTransition(start, NFA.EPSILON, b.start());
        nfa.addTransition(a.end(), NFA.EPSILON, end);
        nfa.addTransition(b.end(), NFA.EPSILON, end);
        return new Fragment(start, end);
    }
}
