package controllers;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import models.automaton.DFA;
import models.automaton.State;

public class Minimizer {

    public DFA minimize(DFA dfa) {
        List<State> states = dfa.getStates().stream().sorted(Comparator.comparingInt(State::getId)).toList();
        List<Character> symbols = dfa.getAlphabet().stream().sorted().toList();
        int sink = states.size();

        Map<State, Integer> indexOf = new HashMap<>();
        for (int i = 0; i < states.size(); i++) indexOf.put(states.get(i), i);

        int[][] next = new int[sink + 1][symbols.size()];
        boolean[] accepting = new boolean[sink + 1];
        for (int i = 0; i < states.size(); i++) {
            accepting[i] = dfa.isFinal(states.get(i));
            for (int k = 0; k < symbols.size(); k++) {
                State target = dfa.transition(states.get(i), symbols.get(k));
                next[i][k] = target == null ? sink : indexOf.get(target);
            }
        }
        Arrays.fill(next[sink], sink);

        int[] classOf = groupEquivalentStates(markDistinguishablePairs(next, accepting));

        DFA minimal = new DFA();
        minimal.setAlphabet(new HashSet<>(dfa.getAlphabet()));
        Map<Integer, State> stateOfClass = new HashMap<>();
        Deque<Integer> pending = new ArrayDeque<>();
        int start = indexOf.get(dfa.getInitialState());
        stateOfClass.put(classOf[start], minimal.newState());
        minimal.setInitialState(stateOfClass.get(classOf[start]));
        pending.add(start);

        while (!pending.isEmpty()) {
            int p = pending.poll();
            State from = stateOfClass.get(classOf[p]);
            if (accepting[p]) minimal.markFinal(from);
            for (int k = 0; k < symbols.size(); k++) {
                int q = next[p][k];
                if (classOf[q] == classOf[sink]) continue;
                State to = stateOfClass.get(classOf[q]);
                if (to == null) {
                    to = minimal.newState();
                    stateOfClass.put(classOf[q], to);
                    pending.add(q);
                }
                minimal.addTransition(from, symbols.get(k), to);
            }
        }
        return minimal;
    }

    private static boolean[][] markDistinguishablePairs(int[][] next, boolean[] accepting) {
        int total = accepting.length;
        boolean[][] marked = new boolean[total][total];
        for (int p = 0; p < total; p++) {
            for (int q = 0; q < total; q++) marked[p][q] = accepting[p] != accepting[q];
        }
        boolean changed = true;
        while (changed) {
            changed = false;
            for (int p = 0; p < total; p++) {
                for (int q = p + 1; q < total; q++) {
                    if (!marked[p][q] && leadToMarkedPair(p, q, next, marked)) {
                        marked[p][q] = true;
                        marked[q][p] = true;
                        changed = true;
                    }
                }
            }
        }
        return marked;
    }

    private static boolean leadToMarkedPair(int p, int q, int[][] next, boolean[][] marked) {
        for (int k = 0; k < next[p].length; k++) {
            if (marked[next[p][k]][next[q][k]]) return true;
        }
        return false;
    }

    private static int[] groupEquivalentStates(boolean[][] distinguishable) {
        int[] classOf = new int[distinguishable.length];
        Arrays.fill(classOf, -1);
        int classes = 0;
        for (int p = 0; p < distinguishable.length; p++) {
            if (classOf[p] != -1) continue;
            for (int q = p; q < distinguishable.length; q++) {
                if (!distinguishable[p][q]) classOf[q] = classes;
            }
            classes++;
        }
        return classOf;
    }
}
