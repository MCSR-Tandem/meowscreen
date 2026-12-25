package com.mcsrtandem.meowscreen.mixin;

import com.mcsrtandem.meowscreen.mode.Resizer;
import com.mcsrtandem.meowscreen.overlay.OverlayRenderer;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderTarget.class)
public abstract class RenderTargetMixin {
    @Redirect(method = "_blitToScreen", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/GlStateManager;_viewport(IIII)V"))
    private void centerFrame(int x, int y, int width, int height, int screenWidth, int screenHeight, boolean toWindow) {
        if (toWindow && Resizer.isActive()) {
            GlStateManager._clearColor(0, 0, 0, 0);
            GlStateManager._clear(GL11.GL_COLOR_BUFFER_BIT, Minecraft.ON_OSX);
            x = (Resizer.getRealWidth() - width) / 2;
            y = (Resizer.getRealHeight() - height) / 2;
        }

        GlStateManager._viewport(x, y, width, height);
    }

    @Inject(method = "_blitToScreen", at = @At("TAIL"))
    private void renderOverlays(int width, int height, boolean toWindow, CallbackInfo ci) {
        if (toWindow) {
            OverlayRenderer.render((RenderTarget) (Object) this);
        }
    }
}
