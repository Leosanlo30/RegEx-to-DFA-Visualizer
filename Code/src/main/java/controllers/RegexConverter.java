package controllers;

import models.automaton.DFA;
import models.automaton.NFA;
import models.regex.RegexNode;

public class RegexConverter implements Converter {

    private final ThompsonConverter thompson = new ThompsonConverter();
    private final SubsetConstructor subsets = new SubsetConstructor();
    private final Minimizer minimizer = new Minimizer();

    @Override
    public ConversionResult convert(String regex) {
        RegexNode root = new Parser(new Lexer(regex).tokenize()).parse();
        NFA nfa = thompson.build(root);
        DFA dfa = subsets.determinize(nfa);
        return new ConversionResult(regex, nfa, dfa, minimizer.minimize(dfa));
    }
}
