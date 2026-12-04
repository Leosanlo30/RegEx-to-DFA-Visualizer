package controllers;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import models.Automaton.DFA;
import models.Automaton.State;

// Minimización con la tabla de pares distinguibles (llenado de tabla).
//
// 1. Se agrega un estado sumidero "virtual" para que toda transición exista (sin modificar el AFD recibido).
// 2. Se marcan los pares (final, no final). Luego, mientras haya cambios, se marca (p, q) si con algún
//    símbolo van a un par ya marcado.
// 3. Los pares sin marcar son equivalentes: cada clase es un estado del AFD mínimo.
// 4. La clase del sumidero (estados que ya no pueden aceptar) no se dibuja, igual que en el AFD de subconjuntos.
// Los estados del AFD mínimo se numeran en orden de recorrido desde el inicial: q0, q1, q2…

public class Minimizer {

    public DFA minimize(DFA dfa) {
        List<State> states = dfa.getStates().stream().sorted(Comparator.comparingInt(State::getId)).toList();
        List<Character> symbols = dfa.getAlphabet().stream().sorted().toList();
        int n = states.size();
        int sink = n; // índice del sumidero virtual
        int total = n + 1;

        Map<State, Integer> index = new HashMap<>();
        for (int i = 0; i < n; i++) index.put(states.get(i), i);

        // next[i][k] = índice del destino de i con el símbolo k (el sumidero si no hay transición)
        int[][] next = new int[total][symbols.size()];
        boolean[] accepting = new boolean[total];
        for (int i = 0; i < n; i++) {
            accepting[i] = dfa.isFinal(states.get(i));
            for (int k = 0; k < symbols.size(); k++) {
                State target = dfa.transition(states.get(i), symbols.get(k));
                next[i][k] = target == null ? sink : index.get(target);
            }
        }
        Arrays.fill(next[sink], sink);

        // Tabla de pares: solo se usa marked[p][q] con p < q
        boolean[][] marked = new boolean[total][total];
        for (int p = 0; p < total; p++) {
            for (int q = p + 1; q < total; q++) marked[p][q] = accepting[p] != accepting[q];
        }
        boolean changed = true;
        while (changed) {
            changed = false;
            for (int p = 0; p < total; p++) {
                for (int q = p + 1; q < total; q++) {
                    if (marked[p][q]) continue;
                    for (int k = 0; k < symbols.size(); k++) {
                        int a = Math.min(next[p][k], next[q][k]);
                        int b = Math.max(next[p][k], next[q][k]);
                        if (a != b && marked[a][b]) {
                            marked[p][q] = true;
                            changed = true;
                            break;
                        }
                    }
                }
            }
        }

        // Clases de equivalencia: classOf[i] = número de clase del estado i
        int[] classOf = new int[total];
        int[] representative = new int[total];
        Arrays.fill(classOf, -1);
        int classes = 0;
        for (int p = 0; p < total; p++) {
            if (classOf[p] != -1) continue;
            classOf[p] = classes;
            representative[classes] = p;
            for (int q = p + 1; q < total; q++) {
                if (!marked[p][q]) classOf[q] = classes;
            }
            classes++;
        }

        return build(classOf, representative, next, accepting, symbols,
                classOf[index.get(dfa.getInitial_state())], classOf[sink], dfa);
    }

    // Arma el AFD mínimo recorriendo las clases a lo ancho desde la del estado inicial
    private static DFA build(int[] classOf, int[] representative, int[][] next, boolean[] accepting,
                             List<Character> symbols, int startClass, int sinkClass, DFA original) {
        DFA minimal = new DFA();
        minimal.setAlphabet(new HashSet<>(original.getAlphabet()));

        Map<Integer, State> stateOfClass = new HashMap<>();
        Deque<Integer> pending = new ArrayDeque<>();
        State q0 = minimal.newState();
        minimal.setInitial_state(q0);
        stateOfClass.put(startClass, q0);
        pending.add(startClass);

        while (!pending.isEmpty()) {
            int current = pending.poll();
            int r = representative[current]; // cualquier estado de la clase sirve
            State from = stateOfClass.get(current);
            if (accepting[r]) minimal.markFinals(from);

            for (int k = 0; k < symbols.size(); k++) {
                int target = classOf[next[r][k]];
                if (target == sinkClass) continue;
                State to = stateOfClass.get(target);
                if (to == null) {
                    to = minimal.newState();
                    stateOfClass.put(target, to);
                    pending.add(target);
                }
                minimal.addTransition(from, symbols.get(k), to);
            }
        }
        return minimal;
    }
}
