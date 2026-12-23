package com.mcsrtandem.meowscreen.ui.widgets.buttons;

import com.mcsrtandem.meowscreen.ui.Theme;
import com.mojang.blaze3d.vertex.PoseStack;
import lombok.Setter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.network.chat.TextComponent;

public class FlatButton extends AbstractButton {
    private boolean clicked;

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
        fill(poseStack, x, y, x + width, y + height, isHovered() || selected ? theme.getHovered() : theme.getWidget());
        font.draw(poseStack, getMessage(), x + (float) (width - font.width(getMessage())) / 2, y + (float) (height - 8) / 2, theme.getText());
    }
}
