package com.mcsrtandem.meowscreen.ui;

import com.mcsrtandem.meowscreen.Meowscreen;
import com.mcsrtandem.meowscreen.overlay.Overlay;
import com.mcsrtandem.meowscreen.overlay.layout.Rect;
import com.mcsrtandem.meowscreen.overlay.layout.Region;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;

public class OverlayDragger {
    private Overlay grabbed;
    private double grabX;
    private double grabY;

    private static double getMouseX() {
        Window window = Minecraft.getInstance().getWindow();
        Rect game = Region.GAME.getRect();
        return game.getX() + Minecraft.getInstance().mouseHandler.xpos() / window.getScreenWidth() * game.getWidth();
    }

    private static double getMouseY() {
        Window window = Minecraft.getInstance().getWindow();
        Rect game = Region.GAME.getRect();
        return game.getY() + Minecraft.getInstance().mouseHandler.ypos() / window.getScreenHeight() * game.getHeight();
    }

    public void grab() {
        grabbed = getHovered();
        if (grabbed != null) {
            grabX = getMouseX() - grabbed.getBounds().getX();
            grabY = getMouseY() - grabbed.getBounds().getY();
        }
    }

    public Overlay getHovered() {
        Overlay hovered = null;
        for (Overlay overlay : Meowscreen.getConfig().getOverlays()) {
            if (overlay.isOnScreen() && overlay.getBounds().contains(getMouseX(), getMouseY())) {
                hovered = overlay;
            }
        }

        return hovered;
    }

    public void drag() {
        if (grabbed != null && grabbed.getBounds() != null) {
            Rect bounds = grabbed.getBounds();
            grabbed.getPosition().moveTo(new Rect(getMouseX() - grabX, getMouseY() - grabY, bounds.getWidth(), bounds.getHeight()));
        }
    }

    public void release() {
        grabbed = null;
    }
}
