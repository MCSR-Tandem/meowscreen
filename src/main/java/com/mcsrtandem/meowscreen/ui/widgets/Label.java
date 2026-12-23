package com.mcsrtandem.meowscreen.ui.widgets;

import com.mcsrtandem.meowscreen.ui.Theme;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.TextComponent;

public class Label extends AbstractWidget {
    public Label(int width, int height, String text) {
        super(0, 0, width, height, new TextComponent(text));
        active = false;
    }

    @Override
    public void renderButton(PoseStack poseStack, int mouseX, int mouseY, float delta) {
        Font font = Minecraft.getInstance().font;
        font.draw(poseStack, getMessage(), x + (float) (width - font.width(getMessage())) / 2, y + (float) (height - 8) / 2, Theme.getCurrent().getText());
    }
}
