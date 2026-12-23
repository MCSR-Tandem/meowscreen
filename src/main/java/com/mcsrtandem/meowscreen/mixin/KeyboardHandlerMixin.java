package com.mcsrtandem.meowscreen.mixin;

import com.mcsrtandem.meowscreen.ui.OverlayScreen;
import com.mcsrtandem.meowscreen.ui.windows.TestWindow;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    private void openSettings(long window, int key, int scanCode, int action, int modifiers, CallbackInfo ci) {
        if (action == GLFW.GLFW_PRESS && OverlayScreen.isToggleKey(key, modifiers)
                && (minecraft.screen == null || minecraft.screen instanceof TitleScreen)) {
            minecraft.setScreen(new OverlayScreen(minecraft.screen, new TestWindow()));
            ci.cancel();
        }
    }
}
