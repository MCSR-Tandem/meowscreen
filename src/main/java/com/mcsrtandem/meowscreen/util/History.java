package com.mcsrtandem.meowscreen.util;

import java.util.ArrayDeque;
import java.util.Deque;

public class History<T> {
    private static final int MAX_STATES = 100;

    private final Deque<T> states = new ArrayDeque<>();
    private final Deque<T> undone = new ArrayDeque<>();

    public void add(T state) {
        states.addLast(state);
        undone.clear();
        if (states.size() > MAX_STATES) {
            states.removeFirst();
        }
    }

    public boolean canUndo() {
        return !states.isEmpty();
    }

    public boolean canRedo() {
        return !undone.isEmpty();
    }

    public T undo(T current) {
        return move(states, undone, current);
    }

    public T redo(T current) {
        return move(undone, states, current);
    }

    public void clear() {
        states.clear();
        undone.clear();
    }

    private T move(Deque<T> from, Deque<T> to, T current) {
        if (from.isEmpty()) {
            return current;
        }

        to.addLast(current);
        return from.removeLast();
    }
}
