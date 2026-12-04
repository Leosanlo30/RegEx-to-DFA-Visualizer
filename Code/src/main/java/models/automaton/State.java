package models.automaton;

public final class State {

    private final int id;

    public State(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof State state && id == state.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return "q" + id;
    }
}
