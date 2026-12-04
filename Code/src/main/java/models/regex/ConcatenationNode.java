package models.regex;

import exceptions.AutomatonException;
import models.automaton.Fragment;
import models.automaton.NFA;

public class ConcatenationNode extends RegexNode {

    private final RegexNode left;
    private final RegexNode right;

    public ConcatenationNode(RegexNode left, RegexNode right) {
        if (left == null || right == null) throw new AutomatonException("La concatenación necesita dos operandos");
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
        nfa.addTransition(a.end(), NFA.EPSILON, b.start());
        return new Fragment(a.start(), b.end());
    }
}
