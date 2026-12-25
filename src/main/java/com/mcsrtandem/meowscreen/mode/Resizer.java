package com.mcsrtandem.meowscreen.mode;

import com.mcsrtandem.meowscreen.Meowscreen;
import com.mcsrtandem.meowscreen.mixin.WindowAccessor;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import lombok.Getter;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

public class Resizer {
    @Getter
    private static int width;

    @Getter
    private static int height;

    @Getter
    private static int realWidth;

    @Getter
    private static int realHeight;

    @Getter
    private static Mode mode;

    private static boolean pending;

    public static boolean isActive() {
        return width > 0 && height > 0;
    }

    public static void applyPending() {
        if (pending) {
            pending = false;
            Minecraft minecraft = Minecraft.getInstance();

            ((WindowAccessor) (Object) minecraft.getWindow()).callRefreshFramebufferSize();
            minecraft.resizeDisplay();
            RenderSystem.disableDepthTest();
        }
    }

    public static void reset() {
        setMode(null);
    }

    private static void setMode(Mode newMode) {
        mode = newMode;
        pending = true;
    }


    public static void onInput(InputConstants.Key key) {
        for (Mode candidate : Meowscreen.getConfig().getModes()) {
            if (candidate.getKey().equals(key.getName())) {
                setMode(candidate == mode ? null : candidate);
                return;
            }
        }
    }

    public static void onResize(Window window) {
        if (mode == null) {
            width = 0;
            height = 0;
            return;
        }

        WindowAccessor accessor = (WindowAccessor) (Object) window;
        accessor.callRefreshFramebufferSize();

        realWidth = window.getWidth();
        realHeight = window.getHeight();

        width = toPixels(mode.getWidth(), realWidth);
        height = toPixels(mode.getHeight(), realHeight);

        accessor.setFramebufferWidth(width);
        accessor.setFramebufferHeight(height);
    }


    public static String getModeName() {
        return mode == null ? Mode.NORMAL : mode.getName();
    }

    public static double toPixels(double size, double available) {
        return size <= 1 ? size * available : size;
    }

    private static int toPixels(double size, int realSize) {
        return Mth.clamp((int) Math.round(toPixels(size, (double) realSize)), 1, RenderSystem.maxSupportedTextureSize());
    }
}
