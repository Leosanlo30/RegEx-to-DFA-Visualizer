package models.regex;

import models.automaton.Fragment;
import models.automaton.NFA;

public abstract class RegexNode {

    public abstract Fragment buildNFA(NFA nfa);
}
