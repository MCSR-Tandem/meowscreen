package com.mcsrtandem.meowscreen.ui;

import com.mcsrtandem.meowscreen.input.Hotkeys;
import com.mcsrtandem.meowscreen.ui.windows.TestWindow;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public class WindowManager {
    private static final Minecraft MINECRAFT = Minecraft.getInstance();
    private static final OverlayDragger DRAGGER = new OverlayDragger();
    private static Window window;
    private static int heldButton = -1;

    public static boolean isOpen() {
        return window != null;
    }

    public static boolean isMouseHeld() {
        return heldButton != -1;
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


    public static void render() {
        if (!isOpen()) {
            return;
        }

        if (heldButton != -1) {
            window.mouseDragged(getMouseX(), getMouseY(), heldButton, 0, 0);
            DRAGGER.drag();
        }

        window.render(new PoseStack(), MINECRAFT.getWindow().getGuiScaledWidth(), MINECRAFT.getWindow().getGuiScaledHeight(),
                (int) getMouseX(), (int) getMouseY(), MINECRAFT.getFrameTime());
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
            Hotkeys.onInput(InputConstants.getKey(key, scanCode));
        }

        if (!isOpen() || action == GLFW.GLFW_RELEASE) {
            return false;
        }

        boolean menuClosed = window.closeMenu();

        if (key == GLFW.GLFW_KEY_ESCAPE && action == GLFW.GLFW_PRESS) {
            if (!menuClosed) {
                close();
            }
        } else if (!window.keyPressed(key, scanCode, modifiers) && key == GLFW.GLFW_KEY_TAB) {
            window.changeFocus((modifiers & GLFW.GLFW_MOD_SHIFT) == 0);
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
            DRAGGER.release();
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

        Hotkeys.onInput(pressed);
        if (!isOpen()) {
            return false;
        }

        heldButton = button;
        if (window.mouseClicked(getMouseX(), getMouseY(), button)) {
            return true;
        }

        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            DRAGGER.grab();
        } else if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT && DRAGGER.getHovered() != null) {
            window.openMenu(window.getOverlayActions(DRAGGER.getHovered()), getMouseX(), getMouseY());
        }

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
