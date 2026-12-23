package com.mcsrtandem.meowscreen.ui.widgets;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.TextComponent;

public class FlatButton extends Button {
    public FlatButton(int x, int y, int width, int height, String text, OnPress onPress) {
        super(x, y, width, height, new TextComponent(text), onPress);
    }

    public FlatButton(int x, int y, int width, int height, String text) {
        super(x, y, width, height, new TextComponent(text), (button) -> {
        });
    }

    @Override
    public void renderButton(PoseStack poseStack, int mouseX, int mouseY, float delta) {
        fill(poseStack, x, y, x + width, y + height, active && isHovered() ? 0xFF4A4A58 : 0xFF33333D);
        drawCenteredString(poseStack, Minecraft.getInstance().font, getMessage(), x + width / 2, y + (height - 8) / 2, active ? 0xFFFFFF : 0x808080);
    }
}
