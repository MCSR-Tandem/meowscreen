package com.mcsrtandem.meowscreen.overlay.layout;

import com.google.gson.annotations.SerializedName;
import com.mcsrtandem.meowscreen.mode.Resizer;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;

public enum Region {
    @SerializedName("screen") SCREEN,
    @SerializedName("game") GAME,
    @SerializedName("left") LEFT,
    @SerializedName("right") RIGHT,
    @SerializedName("above") ABOVE,
    @SerializedName("below") BELOW;

    public Rect getRect() {
        Window window = Minecraft.getInstance().getWindow();
        int screenWidth = Resizer.isActive() ? Resizer.getRealWidth() : window.getWidth();
        int screenHeight = Resizer.isActive() ? Resizer.getRealHeight() : window.getHeight();

        int width = window.getWidth();
        int height = window.getHeight();

        int x = (screenWidth - width) / 2;
        int y = (screenHeight - height) / 2;

        switch (this) {
            case GAME:
                return new Rect(x, y, width, height);
            case LEFT:
                return new Rect(0, 0, x, screenHeight);
            case RIGHT:
                return new Rect(x + width, 0, screenWidth - x - width, screenHeight);
            case ABOVE:
                return new Rect(0, 0, screenWidth, y);
            case BELOW:
                return new Rect(0, y + height, screenWidth, screenHeight - y - height);
            default:
                return new Rect(0, 0, screenWidth, screenHeight);
        }
    }
}
