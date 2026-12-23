package com.mcsrtandem.meowscreen.ui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL11;

public class OverlayScreen extends Screen {
    private final Screen previous;
    private final Window window;
    private boolean placed;

    public OverlayScreen(Screen previous, Window window) {
        super(new TextComponent("Meowscreen"));
        this.previous = previous;
        this.window = window;
    }

    public static boolean isToggleKey(int key, int modifiers) {
        return key == GLFW.GLFW_KEY_I && (modifiers & GLFW.GLFW_MOD_CONTROL) != 0;
    }

    @Override
    protected void init() {
        if (previous != null) {
            previous.resize(minecraft, width, height);
        }

        if (!placed) {
            window.setPosition((width - window.getWidth()) / 2, (height - window.getHeight()) / 2);
            placed = true;
        }

        addWidget(window);
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float delta) {
        if (previous != null) {
            previous.render(poseStack, -1, -1, delta);
        }

        RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);

        window.setPosition(Mth.clamp(window.getX(), 0, Math.max(0, width - window.getWidth())),
                Mth.clamp(window.getY(), 0, Math.max(0, height - window.getHeight())));

        window.render(poseStack, mouseX, mouseY, delta);
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (isToggleKey(key, modifiers)) {
            onClose();
            return true;
        }

        return super.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        minecraft.setScreen(previous);
    }

    @Override
    public void removed() {
        window.onClosed();
    }
}
