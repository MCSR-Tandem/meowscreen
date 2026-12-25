package com.mcsrtandem.meowscreen.ui.widgets;

import com.mcsrtandem.meowscreen.overlay.layout.Rect;
import com.mcsrtandem.meowscreen.overlay.layout.Region;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.TextComponent;
import org.lwjgl.opengl.GL11;

import java.util.function.Consumer;

public class Preview extends AbstractWidget {
    private static final double MARGIN = 1.25;

    private Rect area;
    private Consumer<RenderTarget> content;

    public Preview(int width, int height) {
        super(0, 0, width, height, TextComponent.EMPTY);
        active = false;
    }

    private static void startClipping(Rect box) {
        Rect game = Region.GAME.getRect();
        double bottom = Region.SCREEN.getRect().getHeight() - game.getY() - box.getBottom();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor((int) (game.getX() + box.getX()), (int) bottom, (int) box.getWidth(), (int) box.getHeight());
    }

    private static void drawGame(RenderTarget game) {
        RenderSystem.disableBlend();
        RenderSystem.color4f(1, 1, 1, 1);
        game.bindRead();
        Region.GAME.getRect().drawTexture(0, 1, 1, 0);
        game.unbindRead();
    }

    public void update(Rect area, Consumer<RenderTarget> content) {
        this.area = area;
        this.content = content;
    }

    @Override
    public void renderButton(PoseStack poseStack, int mouseX, int mouseY, float delta) {
        fill(poseStack, x, y, x + width, y + height, 0xFF000000);

        double guiScale = Minecraft.getInstance().getWindow().getGuiScale();
        Rect box = new Rect(x * guiScale, y * guiScale, width * guiScale, height * guiScale);
        double zoom = Math.min(1, Math.min(box.getWidth() / area.getWidth(), box.getHeight() / area.getHeight()) / MARGIN);
        double left = Math.round(box.getX() + (box.getWidth() - area.getWidth() * zoom) / 2 - area.getX() * zoom);
        double top = Math.round(box.getY() + (box.getHeight() - area.getHeight() * zoom) / 2 - area.getY() * zoom);

        startClipping(box);
        RenderSystem.pushMatrix();
        RenderSystem.scaled(1 / guiScale, 1 / guiScale, 1);
        RenderSystem.translated(left, top, 0);
        RenderSystem.scaled(zoom, zoom, 1);
        RenderTarget game = Minecraft.getInstance().getMainRenderTarget();

        drawGame(game);
        content.accept(game);
        RenderSystem.popMatrix();
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }
}
