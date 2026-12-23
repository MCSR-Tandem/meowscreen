package com.mcsrtandem.meowscreen.ui.widgets;

import com.mcsrtandem.meowscreen.ui.Theme;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

import java.math.BigDecimal;
import java.math.MathContext;

public class Slider extends EditBox {
    private static final int KNOB_WIDTH = 4;
    private static final double KEY_STEP = 0.01;

    private final Font font;
    private double min;
    private double max;
    private double value;
    private boolean changed;
    private boolean editing;

    public Slider(Font font, int width, int height, String label) {
        super(font, 0, 0, width, height, new TextComponent(label));
        this.font = font;
        setResponder(this::onTyped);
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

    private void onTyped(String text) {
        boolean valid = false;
        try {
            double typed = Double.parseDouble(text);
            if (typed > 0 && !Double.isInfinite(typed)) {
                changeValue(typed);
                valid = true;
            }
        } catch (NumberFormatException ignored) {
        }

        setTextColor(valid ? 0xE0E0E0 : Theme.getCurrent().getError());
    }

    private void changeValue(double value) {
        this.value = value;
        changed = true;
    }

    private double getPosition() {
        return Mth.clamp(Math.log(value / min) / Math.log(max / min), 0, 1);
    }

    private void setPosition(double position) {
        double exact = min * Math.pow(max / min, Mth.clamp(position, 0, 1));
        changeValue(new BigDecimal(exact).round(new MathContext(2)).doubleValue());
    }

    private void setPositionFromMouse(double mouseX) {
        setPosition((mouseX - x - KNOB_WIDTH / 2.0) / (width - KNOB_WIDTH));
    }

    private String getText() {
        return new BigDecimal(String.valueOf(value)).stripTrailingZeros().toPlainString();
    }

    private void startEditing() {
        editing = true;
        setValue(getText());
        setHighlightPos(0);
    }

    @Override
    public void renderButton(PoseStack poseStack, int mouseX, int mouseY, float delta) {
        if (editing) {
            super.renderButton(poseStack, mouseX, mouseY, delta);
            return;
        }

        Theme theme = Theme.getCurrent();
        int knob = x + (int) Math.round(getPosition() * (width - KNOB_WIDTH));
        fill(poseStack, x, y, x + width, y + height, theme.getWidget());
        fill(poseStack, x, y, knob, y + height, theme.getHovered());
        fill(poseStack, knob, y, knob + KNOB_WIDTH, y + height, theme.getAccent());
        font.draw(poseStack, getText(), x + (float) (width - font.width(getText())) / 2, y + (height - 8) / 2, theme.getText());
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (editing || !isMouseOver(mouseX, mouseY)) {
            return super.mouseClicked(mouseX, mouseY, button);
        }

        if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            startEditing();
        } else if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            setPositionFromMouse(mouseX);
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (!editing && button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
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
            setPosition(getPosition() - KEY_STEP);
        } else if (key == GLFW.GLFW_KEY_RIGHT) {
            setPosition(getPosition() + KEY_STEP);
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
    public void setFocus(boolean focused) {
        super.setFocus(focused);
        if (!focused) {
            editing = false;
        }
    }
}
