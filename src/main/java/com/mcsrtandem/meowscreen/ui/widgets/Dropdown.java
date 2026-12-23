package com.mcsrtandem.meowscreen.ui.widgets;

import com.mcsrtandem.meowscreen.ui.Theme;
import com.mojang.blaze3d.vertex.PoseStack;
import lombok.Getter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Dropdown extends AbstractButton {
    private static final int MAX_ROWS = 5;

    private final Font font = Minecraft.getInstance().font;
    private Map<String, String> options;
    private List<String> values;
    private String value;
    private boolean changed;
    private int scroll;

    @Getter
    private boolean open;

    public Dropdown(int width, int height, String label) {
        super(0, 0, width, height, new TextComponent(label));
    }

    public String update(Map<String, String> options, String value) {
        this.options = options;
        if (!changed) {
            this.value = value;
        }

        changed = false;
        values = new ArrayList<>(options.keySet());
        values.remove(this.value);
        return this.value;
    }

    public void close() {
        open = false;
    }

    public boolean isOverList(double mouseX, double mouseY) {
        return open && mouseX >= x && mouseX < x + width && mouseY >= getListY() && mouseY < getListY() + getRows() * height;
    }

    private int getRows() {
        return Math.min(values.size(), MAX_ROWS);
    }

    private int getListY() {
        int listHeight = getRows() * height;
        boolean fits = y + height + listHeight <= Minecraft.getInstance().getWindow().getGuiScaledHeight();
        return fits ? y + height : y - listHeight;
    }

    private void select(String newValue) {
        value = newValue;
        changed = true;
    }

    @Override
    public void onPress() {
        open = !open;
        scroll = 0;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!isOverList(mouseX, mouseY)) {
            return super.mouseClicked(mouseX, mouseY, button);
        }

        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            select(values.get(scroll + (int) (mouseY - getListY()) / height));
            close();
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        scroll = Mth.clamp(scroll - (int) Math.signum(amount), 0, values.size() - getRows());
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (key == GLFW.GLFW_KEY_UP || key == GLFW.GLFW_KEY_DOWN) {
            List<String> all = new ArrayList<>(options.keySet());
            int index = all.indexOf(value) + (key == GLFW.GLFW_KEY_UP ? -1 : 1);
            select(all.get(Mth.clamp(index, 0, all.size() - 1)));
            return true;
        }

        return super.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public void renderButton(PoseStack poseStack, int mouseX, int mouseY, float delta) {
        renderRow(poseStack, options.get(value), y, isHovered());
        font.draw(poseStack, open ? "^" : "v", x + width - 8, y + (float) (height - 8) / 2, Theme.getCurrent().getText());
    }

    public void renderList(PoseStack poseStack, int mouseX, int mouseY) {
        for (int i = 0; i < getRows(); i++) {
            int rowY = getListY() + i * height;
            boolean hovered = isOverList(mouseX, mouseY) && mouseY >= rowY && mouseY < rowY + height;
            renderRow(poseStack, options.get(values.get(scroll + i)), rowY, hovered);
        }
    }

    private void renderRow(PoseStack poseStack, String text, int rowY, boolean hovered) {
        Theme theme = Theme.getCurrent();
        fill(poseStack, x, rowY, x + width, rowY + height, hovered ? theme.getHovered() : theme.getWidget());
        font.draw(poseStack, font.plainSubstrByWidth(text, width - 6), x + 4, rowY + (float) (height - 8) / 2, theme.getText());
    }
}
