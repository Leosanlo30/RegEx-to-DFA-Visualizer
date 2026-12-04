package controllers;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import models.automaton.DFA;
import models.automaton.NFA;
import models.automaton.State;

public class SubsetConstructor {

    public DFA determinize(NFA nfa) {
        DFA dfa = new DFA();
        dfa.setAlphabet(new HashSet<>(nfa.getAlphabet()));
        List<Character> symbols = nfa.getAlphabet().stream().sorted().toList();

        Map<Set<State>, State> dfaStateOf = new HashMap<>();
        Deque<Set<State>> pending = new ArrayDeque<>();

        Set<State> start = nfa.epsilonClosure(Set.of(nfa.getInitialState()));
        State initial = dfa.newState();
        dfa.setInitialState(initial);
        dfaStateOf.put(start, initial);
        pending.add(start);

        while (!pending.isEmpty()) {
            Set<State> current = pending.poll();
            State from = dfaStateOf.get(current);
            if (!Collections.disjoint(current, nfa.getFinalStates())) dfa.markFinal(from);

            for (char symbol : symbols) {
                Set<State> next = nfa.epsilonClosure(nfa.move(current, symbol));
                if (next.isEmpty()) continue;
                State to = dfaStateOf.get(next);
                if (to == null) {
                    to = dfa.newState();
                    dfaStateOf.put(next, to);
                    pending.add(next);
                }
                dfa.addTransition(from, symbol, to);
            }
        }
        return dfa;
    }
}
