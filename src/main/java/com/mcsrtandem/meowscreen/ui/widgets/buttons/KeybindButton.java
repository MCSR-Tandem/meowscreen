package com.mcsrtandem.meowscreen.ui.widgets.buttons;

import com.mcsrtandem.meowscreen.ui.Theme;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import lombok.Getter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.network.chat.TextComponent;

public class KeybindButton extends AbstractButton {
    private String key;
    private boolean changed;

    @Getter
    private boolean listening;

    public KeybindButton(int width, int height, String label) {
        super(0, 0, width, height, new TextComponent(label));
    }

    public String update(String key) {
        if (!changed) {
            this.key = key;
        }

        changed = false;
        return this.key;
    }

    public void setKey(String key) {
        this.key = key;
        changed = true;
        listening = false;
    }

    public void stopListening() {
        listening = false;
    }

    @Override
    public void onPress() {
        listening = !listening;
    }

    @Override
    public void renderButton(PoseStack poseStack, int mouseX, int mouseY, float delta) {
        Theme theme = Theme.getCurrent();
        Font font = Minecraft.getInstance().font;
        String text = listening ? "..." : InputConstants.getKey(key).getDisplayName().getString();
        fill(poseStack, x, y, x + width, y + height, isHovered() ? theme.getHovered() : theme.getWidget());
        font.draw(poseStack, text, x + (float) (width - font.width(text)) / 2, y + (float) (height - 8) / 2, theme.getText());
    }
}
