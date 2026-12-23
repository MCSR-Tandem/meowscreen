package com.mcsrtandem.meowscreen.ui;

import com.mcsrtandem.meowscreen.ui.widgets.FlatButton;
import com.mojang.blaze3d.vertex.PoseStack;
import lombok.Getter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Widget;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;

import java.util.ArrayList;
import java.util.List;

public abstract class Window extends AbstractContainerEventHandler implements Widget {
    private static final int TITLE_HEIGHT = 18;
    private static final int PADDING = 8;
    private static final int ROW_HEIGHT = 20;
    private static final int ROW_GAP = 4;

    protected final Minecraft minecraft = Minecraft.getInstance();
    private final Font font = minecraft.font;
    private final List<AbstractWidget> widgets = new ArrayList<>();
    private final String title;

    @Getter
    private final int width;

    @Getter
    private int height = TITLE_HEIGHT + PADDING * 2 - ROW_GAP;

    @Getter
    private int x;

    @Getter
    private int y;

    private boolean moving;
    private double grabX;
    private double grabY;

    protected Window(String title, int width) {
        this.title = title;
        this.width = width;
        widgets.add(new FlatButton(width - TITLE_HEIGHT, 0, TITLE_HEIGHT, TITLE_HEIGHT, "x", button -> minecraft.screen.onClose()));
    }

    protected Button addButton(String text, Button.OnPress onPress) {
        if (onPress == null) return addButton(text);
        return addRow(new FlatButton(x + PADDING, getNextRow(), width - PADDING * 2, ROW_HEIGHT, text, onPress));
    }

    protected Button addButton(String text) {
        return addRow(new FlatButton(x + PADDING, getNextRow(), width - PADDING * 2, ROW_HEIGHT, text));
    }

    private <T extends AbstractWidget> T addRow(T widget) {
        widgets.add(widget);
        height += ROW_HEIGHT + ROW_GAP;
        return widget;
    }

    private int getNextRow() {
        return y + height - PADDING + ROW_GAP;
    }

    public void setPosition(int newX, int newY) {
        for (AbstractWidget widget : widgets) {
            widget.x += newX - x;
            widget.y += newY - y;
        }
        x = newX;
        y = newY;
    }

    public void onClosed() {
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float delta) {
        fill(poseStack, x, y, x + width, y + height, 0xF01B1B21);
        fill(poseStack, x, y, x + width, y + TITLE_HEIGHT, 0xFF33333D);
        drawString(poseStack, font, title, x + PADDING, y + 5, 0xFFFFFF);
        for (AbstractWidget widget : widgets) {
            if (widget instanceof EditBox) {
                drawString(poseStack, font, widget.getMessage(), x + PADDING, widget.y + 6, 0xFFFFFF);
            }
            widget.render(poseStack, mouseX, mouseY, delta);
        }
    }

    @Override
    public List<? extends GuiEventListener> children() {
        return widgets;
    }

    @Override
    public void setFocused(GuiEventListener listener) {
        super.setFocused(listener);
        for (AbstractWidget widget : widgets) {
            if (widget instanceof EditBox) {
                ((EditBox) widget).setFocus(widget == listener);
            }
        }
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        moving = false;
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }

        setFocused(null);
        if (!isMouseOver(mouseX, mouseY)) {
            return false;
        }

        moving = mouseY < y + TITLE_HEIGHT;
        grabX = mouseX - x;
        grabY = mouseY - y;
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (moving) {
            setPosition((int) (mouseX - grabX), (int) (mouseY - grabY));
            return true;
        }

        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }
}
