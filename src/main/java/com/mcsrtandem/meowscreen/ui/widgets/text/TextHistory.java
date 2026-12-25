package com.mcsrtandem.meowscreen.ui.widgets.text;

import com.mcsrtandem.meowscreen.util.History;
import lombok.Value;
import net.minecraft.Util;

public class TextHistory {
    private static final int GROUP_TIME = 500;

    private final History<State> history = new History<>();
    private long groupEnd;

    public void add(State state, String newText) {
        long now = Util.getMillis();
        int selected = Math.abs(state.getCursor() - state.getSelection());
        boolean typing = Math.abs(newText.length() - state.getText().length() + selected) <= 1;

        if (!typing || selected > 0 || now >= groupEnd || state.isAfterSpace()) {
            history.add(state);
        }

        groupEnd = typing ? now + GROUP_TIME : 0;
    }

    public boolean canUndo() {
        return history.canUndo();
    }

    public boolean canRedo() {
        return history.canRedo();
    }

    public State undo(State current) {
        groupEnd = 0;
        return history.undo(current);
    }

    public State redo(State current) {
        groupEnd = 0;
        return history.redo(current);
    }

    public void clear() {
        groupEnd = 0;
        history.clear();
    }

    @Value
    public static class State {
        String text;
        int cursor;
        int selection;

        private boolean isAfterSpace() {
            return cursor > 0 && cursor <= text.length() && Character.isWhitespace(text.charAt(cursor - 1));
        }
    }
}
