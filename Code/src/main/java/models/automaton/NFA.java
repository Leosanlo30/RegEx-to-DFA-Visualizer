package models.automaton;

import exceptions.AutomatonException;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class NFA extends Automaton {

    public static final char EPSILON = 'ε';

    private Map<State, Map<Character, Set<State>>> delta = new HashMap<>();

    public Map<State, Map<Character, Set<State>>> getDelta() {
        return delta;
    }

    public void addTransition(State from, char symbol, State to) {
        if (!hasState(from) || !hasState(to)) throw new AutomatonException("El estado no pertenece al AFN");
        delta.computeIfAbsent(from, k -> new HashMap<>())
                .computeIfAbsent(symbol, k -> new HashSet<>())
                .add(to);
        if (symbol != EPSILON) alphabet.add(symbol);
    }

    public Set<State> epsilonClosure(Set<State> start) {
        Set<State> closure = new HashSet<>(start);
        Deque<State> pending = new ArrayDeque<>(start);
        while (!pending.isEmpty()) {
            for (State next : targets(pending.pop(), EPSILON)) {
                if (closure.add(next)) pending.push(next);
            }
        }
        return closure;
    }

    public Set<State> move(Set<State> from, char symbol) {
        Set<State> result = new HashSet<>();
        for (State state : from) {
            result.addAll(targets(state, symbol));
        }
        return result;
    }

    @Override
    public boolean accepts(String input) {
        if (initialState == null) return false;
        Set<State> current = epsilonClosure(Set.of(initialState));
        for (char symbol : input.toCharArray()) {
            current = epsilonClosure(move(current, symbol));
            if (current.isEmpty()) return false;
        }
        return !Collections.disjoint(current, finalStates);
    }

    private Set<State> targets(State state, char symbol) {
        return delta.getOrDefault(state, Map.of()).getOrDefault(symbol, Set.of());
    }
}
