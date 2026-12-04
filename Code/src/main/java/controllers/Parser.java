package controllers;

import controllers.Exceptions.RegexSyntaxException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import models.Regex.ConcatenationNode;
import models.Regex.EpsilonNode;
import models.Regex.KleeneNode;
import models.Regex.RegexNode;
import models.Regex.SymbolNode;
import models.Regex.UnionNode;

// Análisis sintáctico: revisa que los tokens formen una ER válida, los pasa a notación postfija
// (shunting-yard) y con ella arma el árbol de RegexNode.
// Precedencia, de mayor a menor: *  ·  |

public class Parser {

    private final List<Token> tokens;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    public RegexNode parse() {
        checkSyntax();
        return buildTree(toPostfix());
    }

    // Detecta los errores antes de construir nada, para poder decir el tipo y la posición exactos
    private void checkSyntax() {
        if (tokens.isEmpty()) throw error("Escribe una expresión regular.", "Expresión vacía", 0);

        Deque<Token> openGroups = new ArrayDeque<>();
        Token previous = null;
        for (Token t : tokens) {
            TokenType before = previous == null ? null : previous.type();
            boolean noOperandBefore = before == null || before == TokenType.LEFT_PAREN || before == TokenType.UNION;
            switch (t.type()) {
                case LEFT_PAREN -> openGroups.push(t);
                case RIGHT_PAREN -> {
                    if (openGroups.isEmpty()) throw error("Este ')' no tiene un '(' que lo abra.", "Paréntesis sin abrir", t.position());
                    if (before == TokenType.LEFT_PAREN) throw error("El grupo '()' está vacío.", "Grupo vacío", t.position());
                    if (before == TokenType.UNION) throw error("Falta un operando después de '|'.", "Operando faltante", t.position());
                    openGroups.pop();
                }
                case KLEENE -> {
                    if (noOperandBefore) throw error("'*' no tiene a qué aplicarse.", "Operando faltante", t.position());
                }
                case UNION -> {
                    if (noOperandBefore) throw error("Falta un operando antes de '|'.", "Operando faltante", t.position());
                }
                default -> { }
            }
            previous = t;
        }
        if (previous.type() == TokenType.UNION) {
            throw error("Falta un operando después de '|'.", "Operando faltante", previous.position());
        }
        if (!openGroups.isEmpty()) {
            throw error("Falta cerrar este '('.", "Paréntesis sin cerrar", openGroups.peek().position());
        }
    }

    // Shunting-yard. '*' es unario postfijo: ya viene después de su operando, así que va directo a la salida.
    public List<Token> toPostfix() {
        List<Token> output = new ArrayList<>();
        Deque<Token> stack = new ArrayDeque<>();
        for (Token t : tokens) {
            switch (t.type()) {
                case SYMBOL, EPSILON, KLEENE -> output.add(t);
                case LEFT_PAREN -> stack.push(t);
                case RIGHT_PAREN -> {
                    while (!stack.isEmpty() && stack.peek().type() != TokenType.LEFT_PAREN) output.add(stack.pop());
                    if (stack.isEmpty()) throw error("Este ')' no tiene un '(' que lo abra.", "Paréntesis sin abrir", t.position());
                    stack.pop(); // descarta el '('
                }
                case UNION, CONCAT -> {
                    while (!stack.isEmpty() && stack.peek().type() != TokenType.LEFT_PAREN
                            && precedence(stack.peek().type()) >= precedence(t.type())) {
                        output.add(stack.pop());
                    }
                    stack.push(t);
                }
            }
        }
        while (!stack.isEmpty()) {
            Token t = stack.pop();
            if (t.type() == TokenType.LEFT_PAREN) throw error("Falta cerrar este '('.", "Paréntesis sin cerrar", t.position());
            output.add(t);
        }
        return output;
    }

    // Recorre la postfija con una pila de nodos. Al sacar dos nodos, primero sale el derecho.
    private RegexNode buildTree(List<Token> postfix) {
        Deque<RegexNode> stack = new ArrayDeque<>();
        for (Token t : postfix) {
            switch (t.type()) {
                case SYMBOL -> stack.push(new SymbolNode(t.value()));
                case EPSILON -> stack.push(new EpsilonNode());
                case KLEENE -> {
                    if (stack.isEmpty()) throw missingOperand(t);
                    stack.push(new KleeneNode(stack.pop()));
                }
                case UNION, CONCAT -> {
                    if (stack.size() < 2) throw missingOperand(t);
                    RegexNode right = stack.pop();
                    RegexNode left = stack.pop();
                    stack.push(t.type() == TokenType.UNION ? new UnionNode(left, right) : new ConcatenationNode(left, right));
                }
                default -> throw missingOperand(t);
            }
        }
        if (stack.size() != 1) throw error("La expresión está incompleta.", "Expresión incompleta", 0);
        return stack.pop();
    }

    private static int precedence(TokenType type) {
        return switch (type) {
            case KLEENE -> 3;
            case CONCAT -> 2;
            case UNION -> 1;
            default -> 0;
        };
    }

    private static RegexSyntaxException missingOperand(Token t) {
        return error("Falta un operando junto a '" + t.value() + "'.", "Operando faltante", t.position());
    }

    private static RegexSyntaxException error(String message, String type, int position) {
        return new RegexSyntaxException(message, type, position);
    }
}
