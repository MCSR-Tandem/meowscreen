package com.mcsrtandem.meowscreen.overlay.debug;

import com.mcsrtandem.meowscreen.overlay.layout.Rect;
import com.mcsrtandem.meowscreen.ui.Window;
import com.mcsrtandem.meowscreen.util.Colours;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;

public abstract class DebugText extends DebugOverlay {
    private static final int MAX_SIZE = 20;
    private static final int TEXT_HEIGHT = 7;

    private int size = 8;
    private String colour;

    protected DebugText(String name, String colour, double x, double y) {
        super(name, x, y);
        this.colour = colour;
    }

    protected abstract String getText();

    protected abstract String getWidestText();

    protected int getIndent(int freeWidth) {
        return 0;
    }

    @Override
    public void buildSettings(Window window) {
        size = window.addSlider("Size", 1, MAX_SIZE, size);
        colour = window.addColour("Colour", colour);
        super.buildSettings(window);
    }

    @Override
    public boolean isValid() {
        return super.isValid() && size >= 1 && size <= MAX_SIZE && Colours.isValid(colour);
    }

    @Override
    protected Rect draw(RenderTarget game) {
        Font font = Minecraft.getInstance().font;
        int width = font.width(getWidestText()) - 1;
        Rect rect = getPosition().place(width * size, TEXT_HEIGHT * size).round();
        String text = getText();

        if (text != null) {
            double x = rect.getX() + getIndent(width - font.width(text) + 1) * size;
            drawBorder(font, text, x, rect.getY());
            drawText(font, text, x, rect.getY(), colour);
        }

        return rect;
    }

    private void drawBorder(Font font, String text, double x, double y) {
        for (int distance = 1; distance <= getBorder(); distance++) {
            for (int offsetY = -distance; offsetY <= distance; offsetY += distance) {
                for (int offsetX = -distance; offsetX <= distance; offsetX += distance) {
                    drawText(font, text, x + offsetX, y + offsetY, getBorderColour());
                }
            }
        }
    }

    private void drawText(Font font, String text, double x, double y, String colour) {
        PoseStack poseStack = new PoseStack();
        poseStack.translate(x, y, 0);
        poseStack.scale(size, size, 1);
        font.draw(poseStack, text, 0, 0, Colours.parse(colour));
    }
}
