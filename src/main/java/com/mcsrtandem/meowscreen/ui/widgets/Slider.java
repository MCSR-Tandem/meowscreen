package com.mcsrtandem.meowscreen.ui.widgets;

import com.mcsrtandem.meowscreen.ui.Theme;
import com.mcsrtandem.meowscreen.ui.widgets.menu.MenuAction;
import com.mcsrtandem.meowscreen.ui.widgets.text.TextBox;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Collections;
import java.util.List;

public class Slider extends TextBox {
    private static final int KNOB_WIDTH = 3;
    private static final int KNOB_HEIGHT = 9;
    private static final int TRACK_HEIGHT = 3;
    private static final int VALUE_WIDTH = 34;
    private static final int VALUE_GAP = 4;
    private static final double KEY_STEP = 0.01;

    private final Font font = Minecraft.getInstance().font;
    private double min;
    private double max;
    private double value;
    private boolean whole;
    private boolean changed;
    private boolean editing;
    private boolean valid;

    public Slider(int width, int height, String label) {
        super(width, height, label);
    }

    public double update(double min, double max, double value) {
        this.min = min;
        this.max = max;
        if (!changed) {
            this.value = value;
        }

        changed = false;
        return this.value;
    }

    public int update(int min, int max, int value) {
        whole = true;
        return (int) Math.round(Mth.clamp(update((double) min, max, value), min, max));
    }


    @Override
    protected void onTyped(String text) {
        valid = false;

        try {
            double typed = Double.parseDouble(text);
            if ((typed > 0 || typed >= min) && !Double.isInfinite(typed)) {
                changeValue(typed);
                valid = true;
            }
        } catch (NumberFormatException ignored) {
        }
    }

    @Override
    protected int getTextColour() {
        return valid ? super.getTextColour() : Theme.getCurrent().getError();
    }

    private void changeValue(double value) {
        this.value = value;
        changed = true;
    }


    private double getPosition() {
        if (min >= max) {
            return 0;
        }

        return Mth.clamp(min > 0 ? Math.log(value / min) / Math.log(max / min) : (value - min) / (max - min), 0, 1);
    }

    private void setPosition(double position) {
        double clamped = Mth.clamp(position, 0, 1);
        double exact = min > 0 ? min * Math.pow(max / min, clamped) : min + (max - min) * clamped;
        changeValue(whole ? Math.round(exact) : new BigDecimal(exact).round(new MathContext(2)).doubleValue());
    }

    private void step(int direction) {
        if (whole) {
            changeValue(Mth.clamp(value + direction, min, max));
        } else {
            setPosition(getPosition() + direction * KEY_STEP);
        }
    }

    private void setPositionFromMouse(double mouseX) {
        setPosition((mouseX - x - KNOB_WIDTH / 2.0) / (getTrackWidth() - KNOB_WIDTH));
    }

    private int getTrackWidth() {
        return width - VALUE_WIDTH;
    }

    private String getNumber() {
        return new BigDecimal(String.valueOf(value)).stripTrailingZeros().toPlainString();
    }


    @Override
    public List<MenuAction> getMenuActions() {
        return editing ? super.getMenuActions() : Collections.emptyList();
    }

    private void startEditing() {
        editing = true;
        valid = true;
        super.update(getNumber());
        selectAll();
    }


    @Override
    public void renderButton(PoseStack poseStack, int mouseX, int mouseY, float delta) {
        if (editing) {
            super.renderButton(poseStack, mouseX, mouseY, delta);
            return;
        }

        Theme theme = Theme.getCurrent();
        int knob = x + (int) Math.round(getPosition() * (getTrackWidth() - KNOB_WIDTH));
        int trackY = y + (height - TRACK_HEIGHT) / 2;
        int knobY = y + (height - KNOB_HEIGHT) / 2;

        fill(poseStack, x, trackY, x + getTrackWidth(), trackY + TRACK_HEIGHT, isHovered() ? theme.getHovered() : theme.getWidget());
        fill(poseStack, x, trackY, knob, trackY + TRACK_HEIGHT, theme.getAccent());
        fill(poseStack, knob, knobY, knob + KNOB_WIDTH, knobY + KNOB_HEIGHT, theme.getText());

        int boxX = x + getTrackWidth() + VALUE_GAP;
        boolean boxHovered = isHovered() && mouseX >= boxX;
        fill(poseStack, boxX, y, x + width, y + height, boxHovered ? theme.getHovered() : theme.getWidget());
        String number = font.plainSubstrByWidth(getNumber(), x + width - boxX - PADDING);

        font.draw(poseStack, number, x + width - PADDING + 1 - font.width(number), y + (height - 8) / 2, theme.getText());
    }


    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (editing) {
            return super.mouseClicked(mouseX, mouseY, button);
        }

        if (!isMouseOver(mouseX, mouseY)) {
            return false;
        }

        if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT || mouseX >= x + getTrackWidth()) {
            startEditing();
        } else if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            setPositionFromMouse(mouseX);
        }

        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (editing) {
            return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
        }

        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            setPositionFromMouse(mouseX);
        }

        return true;
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        boolean enter = key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER;
        if (editing) {
            if (enter) {
                editing = false;
                return true;
            }

            return super.keyPressed(key, scanCode, modifiers);
        }

        if (enter) {
            startEditing();
        } else if (key == GLFW.GLFW_KEY_LEFT) {
            step(-1);
        } else if (key == GLFW.GLFW_KEY_RIGHT) {
            step(1);
        } else {
            return false;
        }

        return true;
    }

    @Override
    public boolean charTyped(char character, int modifiers) {
        return editing && super.charTyped(character, modifiers);
    }


    @Override
    public boolean isEditing() {
        return editing;
    }

    @Override
    public void setFocus(boolean focused) {
        super.setFocus(focused);
        if (!focused) {
            editing = false;
        }
    }
}
