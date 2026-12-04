package controllers;

import controllers.Exceptions.RegexSyntaxException;
import models.Automaton.DFA;
import models.Automaton.NFA;
import models.Regex.RegexNode;

// Convertidor real: ER → tokens → árbol → AFN (Thompson) → AFD (subconjuntos) → AFD mínimo.
// Si la expresión no es válida lanza RegexSyntaxException con el tipo de error y su posición.

public class RegexConverter implements Converter {

    private final ThompsonConverter thompson = new ThompsonConverter();
    private final SubsetConstructor subsets = new SubsetConstructor();
    private final Minimizer minimizer = new Minimizer();

    @Override
    public ConversionResult convert(String regex) throws RegexSyntaxException {
        RegexNode root = new Parser(new Lexer(regex).tokenize()).parse();
        NFA nfa = thompson.build(root);
        DFA dfa = subsets.determinize(nfa);
        DFA minimalDfa = minimizer.minimize(dfa);
        return new ConversionResult(regex == null ? "" : regex, nfa, dfa, minimalDfa);
    }
}
