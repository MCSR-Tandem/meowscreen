package com.mcsrtandem.meowscreen.overlay.debug.types;

import com.mcsrtandem.meowscreen.overlay.debug.DebugInfo;
import com.mcsrtandem.meowscreen.overlay.debug.DebugOverlay;
import com.mcsrtandem.meowscreen.overlay.layout.Rect;
import com.mcsrtandem.meowscreen.ui.Window;
import com.mcsrtandem.meowscreen.util.Colours;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ResultField;
import org.lwjgl.opengl.GL11;

import java.util.List;

public class PieChart extends DebugOverlay {
    private static final int MIN_SIZE = 50;
    private static final int MAX_SIZE = 1000;

    private int size = 240;

    public PieChart() {
        super("Pie chart", 0.8, 0.6);
    }

    private static void drawSlice(Rect rect, double radius, double start, double percentage, int colour) {
        double centerX = rect.getX() + rect.getWidth() / 2;
        double centerY = rect.getY() + rect.getHeight() / 2;
        int steps = Mth.ceil(percentage);
        BufferBuilder builder = Tesselator.getInstance().getBuilder();

        builder.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
        addVertex(builder, centerX, centerY, colour);

        for (int step = steps; step >= 0; step--) {
            double angle = (start + percentage * step / steps) / 100 * 2 * Math.PI;
            addVertex(builder, centerX + Math.sin(angle) * radius, centerY - Math.cos(angle) * radius, colour);
        }

        Tesselator.getInstance().end();
    }

    private static void addVertex(BufferBuilder builder, double x, double y, int colour) {
        builder.vertex(x, y, 0).color(colour >> 16 & 0xFF, colour >> 8 & 0xFF, colour & 0xFF, 0xFF).endVertex();
    }

    @Override
    public void buildSettings(Window window) {
        size = window.addSlider("Size", MIN_SIZE, MAX_SIZE, size);
        super.buildSettings(window);
    }

    @Override
    public boolean isValid() {
        return super.isValid() && size >= MIN_SIZE && size <= MAX_SIZE;
    }

    @Override
    protected Rect draw(RenderTarget game) {
        Rect rect = getPosition().place(size, size).round();
        List<ResultField> slices = DebugInfo.getPieSlices();
        if (slices.isEmpty()) {
            return rect;
        }

        RenderSystem.disableTexture();
        drawSlice(rect, size / 2.0 + getBorder(), 0, 100, Colours.parse(getBorderColour()));
        double start = 0;

        for (ResultField slice : slices) {
            drawSlice(rect, size / 2.0, start, slice.percentage, slice.getColor());
            start += slice.percentage;
        }

        RenderSystem.enableTexture();
        return rect;
    }
}
