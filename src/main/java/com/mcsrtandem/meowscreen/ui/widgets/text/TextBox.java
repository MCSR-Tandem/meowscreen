package com.mcsrtandem.meowscreen.ui.widgets.text;

import com.mcsrtandem.meowscreen.input.Shortcuts;
import com.mcsrtandem.meowscreen.input.TextInputTracker;
import com.mcsrtandem.meowscreen.ui.Theme;
import com.mcsrtandem.meowscreen.ui.widgets.menu.MenuAction;
import com.mcsrtandem.meowscreen.ui.widgets.menu.MenuOwner;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.font.TextFieldHelper;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

import java.util.Arrays;
import java.util.List;

public class TextBox extends AbstractWidget implements MenuOwner {
    protected static final int PADDING = 3;
    private static final int MAX_LENGTH = 10000;
    private static final int BLINK_TIME = 500;

    private final Minecraft minecraft;
    private final Font font;
    private final TextFieldHelper cursor;
    private final TextHistory history;

    private String text;
    private TextHistory.State lastState;
    private boolean changed;
    private int firstColumn;

    public TextBox(int width, int height, String label) {
        super(0, 0, width, height, new TextComponent(label));

        this.text = "";
        this.lastState = new TextHistory.State("", 0, 0);

        this.minecraft = Minecraft.getInstance();
        this.font = minecraft.font;
        this.cursor = new TextFieldHelper(() -> text, this::changeText, this::getClipboard,
                TextFieldHelper.createClipboardSetter(minecraft), newText -> newText.length() <= MAX_LENGTH);
        this.history = new TextHistory();
    }

    public String update(String value) {
        if (!changed && !text.equals(value)) {
            text = value;
            history.clear();
            cursor.setSelectionRange(0, 0);
            firstColumn = 0;
        }

        changed = false;
        lastState = getState();
        return text;
    }

    public boolean isEditing() {
        return isFocused();
    }

    public void setFocus(boolean focused) {
        setFocused(focused);
    }

    protected void onTyped(String newText) {
    }

    protected int getTextColour() {
        return Theme.getCurrent().getText();
    }


    private void changeText(String newText) {
        history.add(text.equals(lastState.getText()) ? lastState : getState(), newText);
        text = newText;
        changed = true;
        onTyped(text);
    }

    private TextHistory.State getState() {
        return new TextHistory.State(text, cursor.getCursorPos(), cursor.getSelectionPos());
    }

    private void restore(TextHistory.State state) {
        text = state.getText();
        cursor.setSelectionRange(state.getCursor(), state.getSelection());
        changed = true;
        onTyped(text);
    }

    private String getClipboard() {
        return TextFieldHelper.getClipboardContents(minecraft).replaceAll("\\s+", " ");
    }


    @Override
    public List<MenuAction> getMenuActions() {
        return Arrays.asList(
                new MenuAction("Cut", cursor.isSelecting(), () -> edit(cursor::cut)),
                new MenuAction("Copy", cursor.isSelecting(), cursor::copy),
                new MenuAction("Paste", true, () -> edit(cursor::paste)),
                new MenuAction("Select all", !text.isEmpty(), this::selectAll)
        );
    }

    protected void selectAll() {
        edit(cursor::selectAll);
    }

    private void edit(Runnable change) {
        change.run();
        int position = cursor.getCursorPos();
        firstColumn = Math.min(firstColumn, position);

        while (font.width(text.substring(firstColumn, position)) > width - PADDING * 2 - 1) {
            firstColumn++;
        }
    }


    private int getPosition(double mouseX) {
        int offset = Math.max(0, (int) mouseX - x - PADDING + 2);
        return firstColumn + font.plainSubstrByWidth(text.substring(firstColumn), offset).length();
    }

    private int getSelectionStart() {
        return Math.min(cursor.getCursorPos(), cursor.getSelectionPos());
    }

    private int getSelectionEnd() {
        return Math.max(cursor.getCursorPos(), cursor.getSelectionPos());
    }


    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (!isFocused()) {
            return false;
        }

        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            setFocus(false);
        } else if (Shortcuts.isRedo(key, modifiers) && history.canRedo()) {
            edit(() -> restore(history.redo(getState())));
        } else if (Shortcuts.isUndo(key, modifiers) && history.canUndo()) {
            edit(() -> restore(history.undo(getState())));
        } else if (cursor.keyPressed(key)) {
            edit(() -> {
            });
        } else {
            return false;
        }

        return true;
    }

    @Override
    public boolean charTyped(char character, int modifiers) {
        if (!isFocused()) {
            return false;
        }

        edit(() -> cursor.charTyped(character));
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!isMouseOver(mouseX, mouseY)) {
            return false;
        }

        int position = getPosition(mouseX);
        boolean selected = position >= getSelectionStart() && position <= getSelectionEnd();

        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            cursor.setCursorPos(position, Screen.hasShiftDown());
        } else if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT && !selected) {
            cursor.setCursorPos(position, false);
        }

        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        edit(() -> cursor.setCursorPos(getPosition(mouseX), true));
        return true;
    }


    @Override
    public void renderButton(PoseStack poseStack, int mouseX, int mouseY, float delta) {
        if (isFocused()) {
            TextInputTracker.setTextBoxFocused(true);
        }

        Theme theme = Theme.getCurrent();
        fill(poseStack, x, y, x + width, y + height, theme.getWidget());

        String shown = font.plainSubstrByWidth(text.substring(firstColumn), width - PADDING * 2);
        int textY = y + (height - 8) / 2;
        fill(poseStack, getColumnX(shown, getSelectionStart()), textY - 1, getColumnX(shown, getSelectionEnd()), textY + 9, theme.getBackground());
        font.draw(poseStack, shown, x + PADDING, textY, getTextColour());

        if (isFocused() && Util.getMillis() / BLINK_TIME % 2 == 0) {
            int cursorX = getColumnX(shown, cursor.getCursorPos());
            fill(poseStack, cursorX, textY - 1, cursorX + 1, textY + 9, theme.getText());
        }
    }

    private int getColumnX(String shown, int position) {
        int column = Mth.clamp(position - firstColumn, 0, shown.length());
        return x + PADDING + font.width(shown.substring(0, column));
    }
}
