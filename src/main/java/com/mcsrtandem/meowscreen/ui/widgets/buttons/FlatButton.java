package com.mcsrtandem.meowscreen.ui.widgets.buttons;

import com.mcsrtandem.meowscreen.ui.Theme;
import com.mojang.blaze3d.vertex.PoseStack;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.network.chat.TextComponent;

public class FlatButton extends AbstractButton {
    private boolean clicked;

    @Getter
    @Setter
    private boolean selected;

    public FlatButton(int width, int height, String text) {
        super(0, 0, width, height, new TextComponent(text));
    }

    @Override
    public void onPress() {
        clicked = true;
    }

    public boolean consumeClick() {
        boolean wasClicked = clicked;
        clicked = false;
        return wasClicked;
    }

    @Override
    public void renderButton(PoseStack poseStack, int mouseX, int mouseY, float delta) {
        Theme theme = Theme.getCurrent();
        Font font = Minecraft.getInstance().font;
        String text = font.plainSubstrByWidth(getMessage().getString(), width - 2);

        fill(poseStack, x, y, x + width, y + height, selected ? theme.getAccent() : isHovered() ? theme.getHovered() : theme.getWidget());
        font.draw(poseStack, text, x + (width - font.width(text)) / 2, y + (height - 8) / 2, selected ? theme.getBackground() | 0xFF000000 : theme.getText());
    }
}
