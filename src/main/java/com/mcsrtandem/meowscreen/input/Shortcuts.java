package com.mcsrtandem.meowscreen.input;

import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public class Shortcuts {
    public static boolean isUndo(int key, int modifiers) {
        return isControl(modifiers) && key == GLFW.GLFW_KEY_Z && !isShift(modifiers);
    }

    public static boolean isRedo(int key, int modifiers) {
        return isControl(modifiers) && (key == GLFW.GLFW_KEY_Y || key == GLFW.GLFW_KEY_Z && isShift(modifiers));
    }

    private static boolean isControl(int modifiers) {
        return (modifiers & (Minecraft.ON_OSX ? GLFW.GLFW_MOD_SUPER : GLFW.GLFW_MOD_CONTROL)) != 0;
    }

    private static boolean isShift(int modifiers) {
        return (modifiers & GLFW.GLFW_MOD_SHIFT) != 0;
    }
}
