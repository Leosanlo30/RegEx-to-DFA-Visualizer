package controllers;

import exceptions.RegexSyntaxException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import models.regex.ConcatenationNode;
import models.regex.EpsilonNode;
import models.regex.KleeneNode;
import models.regex.RegexNode;
import models.regex.SymbolNode;
import models.regex.UnionNode;

public class Parser {

    private final List<Token> tokens;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    public RegexNode parse() {
        return buildTree(toPostfix());
    }

    public List<Token> toPostfix() {
        checkSyntax();
        List<Token> output = new ArrayList<>();
        Deque<Token> operators = new ArrayDeque<>();
        for (Token token : tokens) {
            switch (token.type()) {
                case SYMBOL, EPSILON, KLEENE -> output.add(token);
                case LEFT_PAREN -> operators.push(token);
                case RIGHT_PAREN -> {
                    while (operators.peek().type() != TokenType.LEFT_PAREN) output.add(operators.pop());
                    operators.pop();
                }
                case UNION, CONCAT -> {
                    while (!operators.isEmpty() && operators.peek().type() != TokenType.LEFT_PAREN
                            && precedence(operators.peek().type()) >= precedence(token.type())) {
                        output.add(operators.pop());
                    }
                    operators.push(token);
                }
            }
        }
        while (!operators.isEmpty()) output.add(operators.pop());
        return output;
    }

    private void checkSyntax() {
        if (tokens.isEmpty()) throw error("Escribe una expresión regular.", "Expresión vacía", 0);

        Deque<Token> openGroups = new ArrayDeque<>();
        Token previous = null;
        for (Token token : tokens) {
            TokenType before = previous == null ? null : previous.type();
            boolean noOperandBefore = before == null || before == TokenType.LEFT_PAREN || before == TokenType.UNION;
            int position = token.position();
            switch (token.type()) {
                case LEFT_PAREN -> openGroups.push(token);
                case RIGHT_PAREN -> {
                    if (openGroups.isEmpty()) throw error("Este ')' no tiene un '(' que lo abra.", "Paréntesis sin abrir", position);
                    if (before == TokenType.LEFT_PAREN) throw error("El grupo '()' está vacío.", "Grupo vacío", position);
                    if (before == TokenType.UNION) throw error("Falta un operando después de '|'.", "Operando faltante", position);
                    openGroups.pop();
                }
                case KLEENE -> {
                    if (noOperandBefore) throw error("'*' no tiene a qué aplicarse.", "Operando faltante", position);
                }
                case UNION -> {
                    if (noOperandBefore) throw error("Falta un operando antes de '|'.", "Operando faltante", position);
                }
                default -> {
                }
            }
            previous = token;
        }
        if (previous.type() == TokenType.UNION) {
            throw error("Falta un operando después de '|'.", "Operando faltante", previous.position());
        }
        if (!openGroups.isEmpty()) {
            throw error("Falta cerrar este '('.", "Paréntesis sin cerrar", openGroups.peek().position());
        }
    }

    private static RegexNode buildTree(List<Token> postfix) {
        Deque<RegexNode> nodes = new ArrayDeque<>();
        for (Token token : postfix) {
            switch (token.type()) {
                case SYMBOL -> nodes.push(new SymbolNode(token.value()));
                case EPSILON -> nodes.push(new EpsilonNode());
                case KLEENE -> nodes.push(new KleeneNode(nodes.pop()));
                case UNION, CONCAT -> {
                    RegexNode right = nodes.pop();
                    RegexNode left = nodes.pop();
                    nodes.push(token.type() == TokenType.UNION ? new UnionNode(left, right) : new ConcatenationNode(left, right));
                }
            }
        }
        return nodes.pop();
    }

    private static int precedence(TokenType type) {
        return switch (type) {
            case CONCAT -> 2;
            case UNION -> 1;
            default -> 0;
        };
    }

    private static RegexSyntaxException error(String message, String type, int position) {
        return new RegexSyntaxException(message, type, position);
    }
}
