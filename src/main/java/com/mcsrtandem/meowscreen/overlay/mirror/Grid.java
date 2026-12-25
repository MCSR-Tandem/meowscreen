package com.mcsrtandem.meowscreen.overlay.mirror;

import com.mcsrtandem.meowscreen.overlay.layout.Rect;
import com.mojang.blaze3d.vertex.PoseStack;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;

@Getter
@Setter
public class Grid {
    private static final int LINE_COLOUR = 0xFFFFFFFF;
    private static final int TEXT_COLOUR = 0xFF000000;
    private static final int[] BOX_COLOURS = {0xFFFFB6C1, 0xFFADD8E6};

    private int labels = 12;
    private int step = 1;

    private static void drawNumber(Font font, String text, int centerX, int centerY, float scale) {
        PoseStack poseStack = new PoseStack();
        poseStack.translate(Math.round(centerX - (font.width(text) - 1) * scale / 2), Math.round(centerY - 3.5F * scale), 0);
        poseStack.scale(scale, scale, 1);
        font.draw(poseStack, text, 0, 0, TEXT_COLOUR);
    }

    private static int getColumnX(Rect target, int columns, double column) {
        return (int) (target.getX() + target.getWidth() * column / columns);
    }

    public void render(Rect target, int columns) {
        int count = Math.min(labels, columns / 2);
        Font font = Minecraft.getInstance().font;
        double fit = 0.9 * target.getWidth() / columns / font.width(String.valueOf(count * step));

        float scale = (float) Math.max(1, fit);
        int spacing = (int) Math.ceil(1 / Math.min(1, fit));

        int halfHeight = Math.round(6 * scale);
        int centerY = (int) (target.getY() + target.getHeight() / 2);

        for (int column = columns / 2 - count; column < columns / 2 + count; column++) {
            GuiComponent.fill(new PoseStack(), getColumnX(target, columns, column), centerY - halfHeight,
                    getColumnX(target, columns, column + 1), centerY + halfHeight, BOX_COLOURS[column % 2]);
        }

        for (int number = spacing; number <= count; number += spacing) {
            String text = String.valueOf(number * step);
            drawNumber(font, text, getColumnX(target, columns, columns / 2 - number + 0.5), centerY, scale);
            drawNumber(font, text, getColumnX(target, columns, columns / 2 + number - 0.5), centerY, scale);
        }

        int center = getColumnX(target, columns, columns / 2);
        GuiComponent.fill(new PoseStack(), center - 1, (int) target.getY(), center + 1, (int) target.getBottom(), LINE_COLOUR);
    }
}
