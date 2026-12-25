package com.mcsrtandem.meowscreen.mixin;

import com.mcsrtandem.meowscreen.Meowscreen;
import com.mojang.blaze3d.platform.Window;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWNativeWin32;
import org.lwjgl.glfw.GLFWVidMode;
import org.lwjgl.system.JNI;
import org.lwjgl.system.Platform;
import org.lwjgl.system.windows.User32;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Window.class)
public abstract class WindowMixin {
    @Shadow
    private int x;

    @Shadow
    private int y;

    @Shadow
    private int width;

    @Shadow
    private int height;

    @Redirect(method = "setMode", at = @At(value = "INVOKE", target = "Lorg/lwjgl/glfw/GLFW;glfwGetWindowMonitor(J)J", remap = false))
    private long isAlreadyFullscreen(long window) {
        boolean borderless = GLFW.glfwGetWindowAttrib(window, GLFW.GLFW_DECORATED) == GLFW.GLFW_FALSE;
        return borderless ? 1 : GLFW.glfwGetWindowMonitor(window);
    }

    @Redirect(method = "setMode", at = @At(value = "INVOKE", target = "Lorg/lwjgl/glfw/GLFW;glfwSetWindowMonitor(JJIIIII)V", remap = false))
    private void setMonitor(long window, long monitor, int newX, int newY, int newWidth, int newHeight, int refreshRate) {
        boolean borderless = monitor != 0 && Meowscreen.getConfig().isBorderless();
        GLFW.glfwSetWindowAttrib(window, GLFW.GLFW_AUTO_ICONIFY, borderless ? GLFW.GLFW_FALSE : GLFW.GLFW_TRUE);

        if (borderless && Platform.get() == Platform.LINUX) {
            GLFWVidMode desktopMode = GLFW.glfwGetVideoMode(monitor);
            width = desktopMode.width();
            height = desktopMode.height();
            GLFW.glfwSetWindowMonitor(window, monitor, x, y, width, height, desktopMode.refreshRate());

            return;
        }

        GLFW.glfwSetWindowAttrib(window, GLFW.GLFW_DECORATED, borderless ? GLFW.GLFW_FALSE : GLFW.GLFW_TRUE);
        if (!borderless) {
            GLFW.glfwSetWindowMonitor(window, monitor, newX, newY, newWidth, newHeight, refreshRate);
            return;
        }

        // gpu drivers like taking the window on windows
        // so we can turn this off to fix that i guess... kindof a hack
        if (Platform.get() == Platform.WINDOWS) {
            long handle = GLFWNativeWin32.glfwGetWin32Window(window);
            long style = User32.GetWindowLongPtr(handle, User32.GWL_STYLE) & ~User32.WS_POPUP;
            JNI.callPPP(handle, User32.GWL_STYLE, style, User32.Functions.SetWindowLongPtr);
        }

        int[] monitorX = new int[1];
        int[] monitorY = new int[1];
        GLFW.glfwGetMonitorPos(monitor, monitorX, monitorY);
        GLFWVidMode videoMode = GLFW.glfwGetVideoMode(monitor);

        x = monitorX[0];
        y = monitorY[0];
        width = videoMode.width();
        height = videoMode.height();
        GLFW.glfwSetWindowMonitor(window, 0, x, y, width, height, GLFW.GLFW_DONT_CARE);
    }
}
