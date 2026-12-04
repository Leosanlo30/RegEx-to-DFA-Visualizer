package models.automaton;

import exceptions.AutomatonException;
import java.util.HashSet;
import java.util.Set;

public abstract class Automaton implements Simulable {

    protected State initialState;
    protected Set<State> states = new HashSet<>();
    protected Set<Character> alphabet = new HashSet<>();
    protected Set<State> finalStates = new HashSet<>();
    private int nextId;

    public State getInitialState() {
        return initialState;
    }

    public void setInitialState(State initialState) {
        this.initialState = initialState;
    }

    public Set<State> getStates() {
        return states;
    }

    public Set<Character> getAlphabet() {
        return alphabet;
    }

    public void setAlphabet(Set<Character> alphabet) {
        this.alphabet = alphabet;
    }

    public Set<State> getFinalStates() {
        return finalStates;
    }

    public State newState() {
        State state = new State(nextId);
        addState(state);
        return state;
    }

    public void addState(State state) {
        if (state == null) throw new AutomatonException("El estado no puede ser nulo");
        states.add(state);
        nextId = Math.max(nextId, state.getId() + 1);
    }

    public void markFinal(State state) {
        if (!hasState(state)) throw new AutomatonException("El estado " + state + " no pertenece al autómata");
        finalStates.add(state);
    }

    public boolean isFinal(State state) {
        return finalStates.contains(state);
    }

    public boolean hasState(State state) {
        return states.contains(state);
    }
}
