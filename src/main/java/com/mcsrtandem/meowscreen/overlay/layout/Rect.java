package com.mcsrtandem.meowscreen.overlay.layout;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import lombok.Value;
import org.lwjgl.opengl.GL11;

@Value
public class Rect {
    double x;
    double y;
    double width;
    double height;

    public double getRight() {
        return x + width;
    }

    public double getBottom() {
        return y + height;
    }

    public boolean isEmpty() {
        return width < 1 || height < 1;
    }

    public boolean contains(double pointX, double pointY) {
        return pointX >= x && pointX < getRight() && pointY >= y && pointY < getBottom();
    }

    public void drawTexture(float left, float top, float right, float bottom) {
        BufferBuilder builder = Tesselator.getInstance().getBuilder();
        builder.begin(GL11.GL_QUADS, DefaultVertexFormat.POSITION_TEX);

        builder.vertex(x, getBottom(), 0).uv(left, bottom).endVertex();
        builder.vertex(getRight(), getBottom(), 0).uv(right, bottom).endVertex();
        builder.vertex(getRight(), y, 0).uv(right, top).endVertex();
        builder.vertex(x, y, 0).uv(left, top).endVertex();

        Tesselator.getInstance().end();
    }

    public Rect round() {
        return new Rect(Math.round(x), Math.round(y), Math.round(width), Math.round(height));
    }
}
