package controllers;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import models.Automaton.DFA;
import models.Automaton.NFA;
import models.Automaton.State;

// Construcción de subconjuntos: AFN → AFD.
// Cada estado del AFD representa un conjunto de estados del AFN. Se usan epsilonClosure y move del NFA.
// Si un símbolo lleva al conjunto vacío no se pone transición: el AFD queda parcial (sin estado sumidero).

public class SubsetConstructor {

    public DFA determinize(NFA nfa) {
        DFA dfa = new DFA();
        dfa.setAlphabet(new HashSet<>(nfa.getAlphabet()));
        List<Character> symbols = nfa.getAlphabet().stream().sorted().toList(); // orden fijo: q0, q1… salen igual siempre

        Map<Set<State>, State> dfaStateOf = new HashMap<>();
        Deque<Set<State>> pending = new ArrayDeque<>();

        Set<State> start = nfa.epsilonClosure(Set.of(nfa.getInitial_state()));
        State q0 = dfa.newState();
        dfa.setInitial_state(q0);
        dfaStateOf.put(start, q0);
        pending.add(start);

        while (!pending.isEmpty()) {
            Set<State> current = pending.poll();
            State from = dfaStateOf.get(current);
            if (!Collections.disjoint(current, nfa.getFinal_states())) dfa.markFinals(from);

            for (char c : symbols) {
                Set<State> next = nfa.epsilonClosure(nfa.move(current, c));
                if (next.isEmpty()) continue;
                State to = dfaStateOf.get(next);
                if (to == null) { // conjunto nuevo
                    to = dfa.newState();
                    dfaStateOf.put(next, to);
                    pending.add(next);
                }
                dfa.addTransition(from, c, to);
            }
        }
        return dfa;
    }
}
