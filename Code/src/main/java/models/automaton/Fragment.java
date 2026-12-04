package models.automaton;

import exceptions.AutomatonException;

public record Fragment(State start, State end) {

    public Fragment {
        if (start == null || end == null) throw new AutomatonException("Un fragmento necesita estado inicial y final");
    }
}
