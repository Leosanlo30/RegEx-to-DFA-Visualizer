package controllers;

import java.util.Objects;
import models.automaton.DFA;
import models.automaton.NFA;

public record ConversionResult(String regex, NFA nfa, DFA dfa, DFA minimalDfa) {

    public ConversionResult {
        Objects.requireNonNull(regex, "regex");
        Objects.requireNonNull(minimalDfa, "minimalDfa");
    }

    public static ConversionResult ofMinimal(String regex, DFA minimalDfa) {
        return new ConversionResult(regex, null, null, minimalDfa);
    }

    public boolean hasPipeline() {
        return nfa != null && dfa != null;
    }
}
