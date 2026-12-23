package com.mcsrtandem.meowscreen.ui;

import com.mcsrtandem.meowscreen.ui.windows.TestWindow;
import com.mcsrtandem.meowscreen.util.Resizer;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL11;

public class Overlay {
    private static final Minecraft MINECRAFT = Minecraft.getInstance();
    private static Window window;
    private static int heldButton = -1;

    public static boolean isOpen() {
        return window != null;
    }

    public static void open() {
        window = new TestWindow();
        MINECRAFT.mouseHandler.releaseMouse();
        KeyMapping.releaseAll();
    }

    public static void close() {
        window.onClosed();
        window = null;
        if (MINECRAFT.screen == null && MINECRAFT.level != null) {
            MINECRAFT.mouseHandler.grabMouse();
        }
    }

    public static void render(float delta) {
        if (!isOpen()) {
            return;
        }

        if (heldButton != -1) {
            window.mouseDragged(getMouseX(), getMouseY(), heldButton, 0, 0);
        }

        RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
        window.render(new PoseStack(), MINECRAFT.getWindow().getGuiScaledWidth(), MINECRAFT.getWindow().getGuiScaledHeight(),
                (int) getMouseX(), (int) getMouseY(), delta);
    }

    public static boolean onKey(int key, int scanCode, int action, int modifiers) {
        if (isOpen() && action == GLFW.GLFW_PRESS) {
            InputConstants.Key pressed = key == GLFW.GLFW_KEY_ESCAPE ? InputConstants.UNKNOWN : InputConstants.getKey(key, scanCode);
            if (window.bindKey(pressed.getName())) {
                return true;
            }
        }

        if (action == GLFW.GLFW_PRESS && key == GLFW.GLFW_KEY_I && (modifiers & GLFW.GLFW_MOD_CONTROL) != 0) {
            if (isOpen()) {
                close();
            } else {
                open();
            }
            return true;
        }

        if (action == GLFW.GLFW_PRESS) {
            Resizer.onInput(InputConstants.getKey(key, scanCode));
        }

        if (!isOpen() || action == GLFW.GLFW_RELEASE) {
            return false;
        }

        if (key == GLFW.GLFW_KEY_ESCAPE && action == GLFW.GLFW_PRESS) {
            close();
        } else if (key == GLFW.GLFW_KEY_TAB) {
            window.changeFocus((modifiers & GLFW.GLFW_MOD_SHIFT) == 0);
        } else {
            window.keyPressed(key, scanCode, modifiers);
        }
        return true;
    }

    public static boolean onChar(int character, int modifiers) {
        if (!isOpen()) {
            return false;
        }

        window.charTyped((char) character, modifiers);
        return true;
    }

    public static boolean onMouseButton(int button, int action) {
        if (action == GLFW.GLFW_RELEASE) {
            if (button != heldButton) {
                return false;
            }

            heldButton = -1;
            if (isOpen()) {
                window.mouseReleased(getMouseX(), getMouseY(), button);
            }
            return true;
        }

        InputConstants.Key pressed = InputConstants.Type.MOUSE.getOrCreate(button);
        if (isOpen() && button != GLFW.GLFW_MOUSE_BUTTON_LEFT && window.bindKey(pressed.getName())) {
            heldButton = button;
            return true;
        }

        Resizer.onInput(pressed);
        if (!isOpen()) {
            return false;
        }

        heldButton = button;
        window.mouseClicked(getMouseX(), getMouseY(), button);
        return true;
    }

    public static boolean onScroll(double amount) {
        if (!isOpen()) {
            return false;
        }

        window.mouseScrolled(getMouseX(), getMouseY(), amount);
        return true;
    }

    private static double getMouseX() {
        return MINECRAFT.mouseHandler.xpos() * MINECRAFT.getWindow().getGuiScaledWidth() / MINECRAFT.getWindow().getScreenWidth();
    }

    private static double getMouseY() {
        return MINECRAFT.mouseHandler.ypos() * MINECRAFT.getWindow().getGuiScaledHeight() / MINECRAFT.getWindow().getScreenHeight();
    }
}
