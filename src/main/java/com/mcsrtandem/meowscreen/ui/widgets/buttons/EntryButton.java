package com.mcsrtandem.meowscreen.ui.widgets.buttons;

import com.mcsrtandem.meowscreen.ui.Theme;
import com.mcsrtandem.meowscreen.ui.widgets.menu.MenuAction;
import com.mcsrtandem.meowscreen.ui.widgets.menu.MenuOwner;
import com.mojang.blaze3d.vertex.PoseStack;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;

import java.util.Collections;
import java.util.List;

public class EntryButton extends FlatButton implements MenuOwner {
    private static final int PADDING = 6;

    @Getter
    @Setter
    private List<MenuAction> menuActions = Collections.emptyList();

    public EntryButton(int width, int height, String text) {
        super(width, height, text);
    }

    @Override
    public void renderButton(PoseStack poseStack, int mouseX, int mouseY, float delta) {
        Theme theme = Theme.getCurrent();
        Font font = Minecraft.getInstance().font;
        if (isSelected() || isHovered()) {
            fill(poseStack, x, y, x + width, y + height, isSelected() ? theme.getHovered() : theme.getWidget());
        }

        font.draw(poseStack, font.plainSubstrByWidth(getMessage().getString(), width - PADDING), x + PADDING, y + (height - 8) / 2, theme.getText());
    }
}
