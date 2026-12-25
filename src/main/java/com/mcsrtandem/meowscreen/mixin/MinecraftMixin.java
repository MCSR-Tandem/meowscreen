package com.mcsrtandem.meowscreen.mixin;

import com.mcsrtandem.meowscreen.input.TextInputTracker;
import com.mcsrtandem.meowscreen.mode.Resizer;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    @Final
    private Window window;

    @Inject(method = "resizeDisplay", at = @At("HEAD"))
    private void applySize(CallbackInfo ci) {
        Resizer.onResize(window);
    }

    @Inject(method = "runTick", at = @At("HEAD"))
    private void onFrameStart(CallbackInfo ci) {
        TextInputTracker.setTextBoxFocused(false);
        Resizer.applyPending();
    }
}
