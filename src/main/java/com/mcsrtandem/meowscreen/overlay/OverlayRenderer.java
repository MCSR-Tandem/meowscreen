package com.mcsrtandem.meowscreen.overlay;

import com.mcsrtandem.meowscreen.Meowscreen;
import com.mcsrtandem.meowscreen.overlay.layout.Rect;
import com.mcsrtandem.meowscreen.overlay.layout.Region;
import com.mcsrtandem.meowscreen.ui.Theme;
import com.mcsrtandem.meowscreen.ui.WindowManager;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import org.lwjgl.opengl.GL11;

public class OverlayRenderer {
    public static void render(RenderTarget game) {
        setupProjection(Region.SCREEN.getRect(), 1);

        for (Overlay overlay : Meowscreen.getConfig().getOverlays()) {
            if (overlay.isVisible()) {
                overlay.render(game);
                if (WindowManager.isOpen() && overlay.getBounds() != null) {
                    drawOutline(overlay.getBounds());
                }
            }
        }

        setupProjection(Region.GAME.getRect(), Minecraft.getInstance().getWindow().getGuiScale());
        WindowManager.render();
    }

    private static void drawOutline(Rect rect) {
        int left = (int) rect.getX();
        int top = (int) rect.getY();
        int right = (int) rect.getRight();
        int bottom = (int) rect.getBottom();
        int colour = Theme.getCurrent().getAccent();
        PoseStack poseStack = new PoseStack();

        GuiComponent.fill(poseStack, left, top, right, top + 1, colour);
        GuiComponent.fill(poseStack, left, bottom - 1, right, bottom, colour);
        GuiComponent.fill(poseStack, left, top, left + 1, bottom, colour);
        GuiComponent.fill(poseStack, right - 1, top, right, bottom, colour);
    }

    private static void setupProjection(Rect rect, double scale) {
        int bottom = (int) (Region.SCREEN.getRect().getHeight() - rect.getBottom());
        RenderSystem.viewport((int) rect.getX(), bottom, (int) rect.getWidth(), (int) rect.getHeight());

        RenderSystem.matrixMode(GL11.GL_PROJECTION);
        RenderSystem.loadIdentity();
        RenderSystem.ortho(0, rect.getWidth() / scale, rect.getHeight() / scale, 0, 1000, 3000);

        RenderSystem.matrixMode(GL11.GL_MODELVIEW);
        RenderSystem.loadIdentity();
        RenderSystem.translatef(0, 0, -2000);
    }
}
