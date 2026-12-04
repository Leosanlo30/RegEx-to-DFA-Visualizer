package models.automaton;

import exceptions.AutomatonException;
import java.util.HashMap;
import java.util.Map;

public class DFA extends Automaton {

    private Map<State, Map<Character, State>> delta = new HashMap<>();

    public Map<State, Map<Character, State>> getDelta() {
        return delta;
    }

    public void addTransition(State from, char symbol, State to) {
        if (!hasState(from) || !hasState(to)) throw new AutomatonException("El estado no pertenece al AFD");
        if (symbol == NFA.EPSILON) throw new AutomatonException("Un AFD no admite transiciones ε");
        State current = transition(from, symbol);
        if (current != null && !current.equals(to)) {
            throw new AutomatonException("Ya existe una transición de " + from + " con '" + symbol + "'");
        }
        delta.computeIfAbsent(from, k -> new HashMap<>()).put(symbol, to);
        alphabet.add(symbol);
    }

    public State transition(State from, char symbol) {
        Map<Character, State> row = delta.get(from);
        return row == null ? null : row.get(symbol);
    }

    @Override
    public boolean accepts(String input) {
        State current = initialState;
        if (current == null) return false;
        for (char symbol : input.toCharArray()) {
            current = transition(current, symbol);
            if (current == null) return false;
        }
        return isFinal(current);
    }
}
