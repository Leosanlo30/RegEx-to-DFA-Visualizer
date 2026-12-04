package models.regex;

import exceptions.InvalidAlphabetException;
import models.automaton.Fragment;
import models.automaton.NFA;
import models.automaton.State;

public class SymbolNode extends RegexNode {

    private final char symbol;

    public SymbolNode(char symbol) {
        if (!isAlphabetSymbol(symbol)) {
            throw new InvalidAlphabetException("'" + symbol + "' no es un símbolo del alfabeto");
        }
        this.symbol = symbol;
    }

    public static boolean isAlphabetSymbol(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9');
    }

    public char getSymbol() {
        return symbol;
    }

    @Override
    public Fragment buildNFA(NFA nfa) {
        State start = nfa.newState();
        State end = nfa.newState();
        nfa.addTransition(start, symbol, end);
        return new Fragment(start, end);
    }
}
