package com.mcsrtandem.meowscreen.ui.widgets;

import com.mcsrtandem.meowscreen.ui.Theme;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

public class ScrollBar extends AbstractWidget {
    public static final int WIDTH = 5;
    private static final int MIN_THUMB_HEIGHT = 10;

    private int total;
    private int shown;
    private double first;
    private double grabY;
    private boolean dragging;

    public ScrollBar() {
        super(0, 0, WIDTH, 0, new TextComponent(""));
    }

    public void update(int total, int shown) {
        this.total = total;
        this.shown = shown;
        visible = total > shown;
        moveTo(first);
    }

    public void place(int x, int y, int height) {
        this.x = x;
        this.y = y;
        this.height = height;
    }

    public int getFirst() {
        return (int) Math.round(first);
    }

    public void scroll(int rows) {
        moveTo(getFirst() + rows);
    }


    private void moveTo(double row) {
        first = Mth.clamp(row, 0, Math.max(0, total - shown));
    }

    private int getThumbHeight() {
        return Math.max(MIN_THUMB_HEIGHT, height * shown / total);
    }

    private int getThumbY() {
        return y + (int) Math.round((height - getThumbHeight()) * first / (total - shown));
    }

    private void dragTo(double mouseY) {
        moveTo((mouseY - grabY - y) * (total - shown) / (height - getThumbHeight()));
    }


    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT || !isMouseOver(mouseX, mouseY)) {
            return false;
        }

        boolean onThumb = mouseY >= getThumbY() && mouseY < getThumbY() + getThumbHeight();
        grabY = onThumb ? mouseY - getThumbY() : getThumbHeight() / 2.0;
        dragging = true;
        dragTo(mouseY);

        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragging && visible) {
            dragTo(mouseY);
        }

        return dragging;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = false;
        return true;
    }

    @Override
    public boolean changeFocus(boolean forward) {
        return false;
    }


    @Override
    public void renderButton(PoseStack poseStack, int mouseX, int mouseY, float delta) {
        Theme theme = Theme.getCurrent();
        int thumbY = getThumbY();
        fill(poseStack, x + 1, y, x + WIDTH - 1, y + height, theme.getWidget());
        fill(poseStack, x + 1, thumbY, x + WIDTH - 1, thumbY + getThumbHeight(), dragging || isHovered() ? theme.getAccent() : theme.getComment());
    }
}
