package com.mcsrtandem.meowscreen.mirror;

import com.mcsrtandem.meowscreen.mode.Mode;
import com.mcsrtandem.meowscreen.util.Resizer;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import org.lwjgl.opengl.GL11;

public class MirrorRenderer {
    private static final int COLUMNS = 30;
    private static final int SOURCE_HEIGHT = 1300;
    private static final int LABELS = 12;
    private static final int MIN_WIDTH = 20;
    private static final int LINE_COLOR = 0xFFFFFFFF;
    private static final int TEXT_COLOR = 0xFF000000;
    private static final int[] LABEL_COLORS = {0xFFFFB6C1, 0xFFADD8E6};

    public static void render(RenderTarget target) {
        Mode mode = Resizer.getMode();
        int gap = (Resizer.getRealWidth() - Resizer.getWidth()) / 2;
        if (mode == null || !mode.isMirror() || !Resizer.isActive() || gap < MIN_WIDTH) {
            return;
        }

        int left = gap / 10;
        int right = gap - left;
        int top = Resizer.getRealHeight() / 8;
        int bottom = Resizer.getRealHeight() - top;

        setupProjection();
        drawFrame(target, left, right, top, bottom);
        drawLabels(left, right, (top + bottom) / 2);

        int center = getColumnX(left, right, COLUMNS / 2);
        GuiComponent.fill(new PoseStack(), center - 1, top, center + 1, bottom, LINE_COLOR);
    }

    private static void setupProjection() {
        RenderSystem.viewport(0, 0, Resizer.getRealWidth(), Resizer.getRealHeight());
        RenderSystem.matrixMode(GL11.GL_PROJECTION);
        RenderSystem.loadIdentity();
        RenderSystem.ortho(0, Resizer.getRealWidth(), Resizer.getRealHeight(), 0, 1000, 3000);
        RenderSystem.matrixMode(GL11.GL_MODELVIEW);
        RenderSystem.loadIdentity();
        RenderSystem.translatef(0, 0, -2000);
    }

    private static void drawFrame(RenderTarget target, int left, int right, int top, int bottom) {
        float halfU = Math.min(0.5F, COLUMNS / 2F / Resizer.getWidth());
        float halfV = Math.min(0.5F, SOURCE_HEIGHT / 2F / Resizer.getHeight());

        target.bindRead();
        BufferBuilder builder = Tesselator.getInstance().getBuilder();
        builder.begin(GL11.GL_QUADS, DefaultVertexFormat.POSITION_TEX);
        builder.vertex(left, bottom, 0).uv(0.5F - halfU, 0.5F - halfV).endVertex();
        builder.vertex(right, bottom, 0).uv(0.5F + halfU, 0.5F - halfV).endVertex();
        builder.vertex(right, top, 0).uv(0.5F + halfU, 0.5F + halfV).endVertex();
        builder.vertex(left, top, 0).uv(0.5F - halfU, 0.5F + halfV).endVertex();
        Tesselator.getInstance().end();
        target.unbindRead();
    }

    private static void drawLabels(int left, int right, int centerY) {
        Font font = Minecraft.getInstance().font;
        float scale = 0.9F * (right - left) / COLUMNS / font.width(String.valueOf(LABELS));
        int halfHeight = Math.round(6 * scale);

        for (int i = -LABELS; i < LABELS; i++) {
            int column = COLUMNS / 2 + i;
            int columnLeft = getColumnX(left, right, column);
            int columnRight = getColumnX(left, right, column + 1);
            String text = String.valueOf(i < 0 ? -i : i + 1);

            PoseStack poseStack = new PoseStack();
            GuiComponent.fill(poseStack, columnLeft, centerY - halfHeight, columnRight, centerY + halfHeight, LABEL_COLORS[column % 2]);
            poseStack.translate((columnLeft + columnRight) / 2F, centerY, 0);
            poseStack.scale(scale, scale, 1);
            font.draw(poseStack, text, -(font.width(text) - 1) / 2F, -3.5F, TEXT_COLOR);
        }
    }

    private static int getColumnX(int left, int right, int column) {
        return left + (right - left) * column / COLUMNS;
    }
}
