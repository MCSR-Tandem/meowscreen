package com.mcsrtandem.meowscreen.ui.widgets;

import com.mcsrtandem.meowscreen.ui.Theme;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.TextComponent;

public class Label extends AbstractWidget {
    private final boolean error;

    public Label(int width, int height, String text, boolean error) {
        super(0, 0, width, height, new TextComponent(text));
        this.error = error;
        active = false;
    }

    @Override
    public void renderButton(PoseStack poseStack, int mouseX, int mouseY, float delta) {
        Font font = Minecraft.getInstance().font;
        String text = font.plainSubstrByWidth(getMessage().getString(), width);
        font.draw(poseStack, text, x, y + (height - 8) / 2, error ? Theme.getCurrent().getError() : Theme.getCurrent().getComment());
    }
}
