package com.mcsrtandem.meowscreen.ui.widgets.menu;

import com.mcsrtandem.meowscreen.ui.Theme;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;

import java.util.List;

public class ContextMenu {
    private static final int ROW_HEIGHT = 12;
    private static final int PADDING = 5;

    private final Font font = Minecraft.getInstance().font;
    private final List<MenuAction> actions;
    private final int x;
    private final int y;
    private final int width;
    private final int height;

    public ContextMenu(List<MenuAction> actions, int mouseX, int mouseY, int screenWidth, int screenHeight) {
        this.actions = actions;
        width = actions.stream().mapToInt(action -> font.width(action.getText())).max().orElse(0) + PADDING * 2;
        height = actions.size() * ROW_HEIGHT;
        x = Math.max(0, Math.min(mouseX, screenWidth - width - 1));
        y = Math.max(0, Math.min(mouseY, screenHeight - height - 1));
    }

    public boolean isMouseOver(double mouseX, double mouseY) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    public void click(double mouseY) {
        MenuAction action = actions.get((int) (mouseY - y) / ROW_HEIGHT);
        if (action.isEnabled()) {
            action.getTask().run();
        }
    }

    public void render(PoseStack poseStack, int mouseX, int mouseY) {
        Theme theme = Theme.getCurrent();
        GuiComponent.fill(poseStack, x - 1, y - 1, x + width + 1, y + height + 1, theme.getComment());
        for (int i = 0; i < actions.size(); i++) {
            MenuAction action = actions.get(i);
            int rowY = y + i * ROW_HEIGHT;
            boolean hovered = action.isEnabled() && isMouseOver(mouseX, mouseY) && mouseY >= rowY && mouseY < rowY + ROW_HEIGHT;

            GuiComponent.fill(poseStack, x, rowY, x + width, rowY + ROW_HEIGHT, hovered ? theme.getHovered() : theme.getWidget());
            font.draw(poseStack, action.getText(), x + PADDING, rowY + (ROW_HEIGHT - 8) / 2, action.isEnabled() ? theme.getText() : theme.getComment());
        }
    }
}
