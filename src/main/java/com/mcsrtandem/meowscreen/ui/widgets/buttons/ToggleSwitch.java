package com.mcsrtandem.meowscreen.ui.widgets.buttons;

import com.mcsrtandem.meowscreen.ui.Theme;
import com.mojang.blaze3d.vertex.PoseStack;

public class ToggleSwitch extends FlatButton {
    public static final int WIDTH = 18;
    private static final int TRACK_HEIGHT = 9;
    private static final int KNOB_SIZE = 7;

    public ToggleSwitch(int height, String label) {
        super(WIDTH, height, label);
    }

    public boolean update(boolean value) {
        setSelected(consumeClick() != value);
        return isSelected();
    }

    @Override
    public void renderButton(PoseStack poseStack, int mouseX, int mouseY, float delta) {
        Theme theme = Theme.getCurrent();
        int top = y + (height - TRACK_HEIGHT) / 2;
        int knob = isSelected() ? x + WIDTH - KNOB_SIZE - 1 : x + 1;

        fill(poseStack, x, top, x + WIDTH, top + TRACK_HEIGHT, isSelected() ? theme.getAccent() : isHovered() ? theme.getHovered() : theme.getWidget());
        fill(poseStack, knob, top + 1, knob + KNOB_SIZE, top + 1 + KNOB_SIZE, isSelected() ? theme.getBackground() | 0xFF000000 : theme.getComment());
    }
}
