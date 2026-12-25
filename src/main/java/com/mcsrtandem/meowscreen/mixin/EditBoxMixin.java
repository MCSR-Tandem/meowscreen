package com.mcsrtandem.meowscreen.mixin;

import com.mcsrtandem.meowscreen.input.TextInputTracker;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EditBox.class)
public abstract class EditBoxMixin {
    @Shadow
    public abstract boolean canConsumeInput();

    @Inject(method = "renderButton", at = @At("HEAD"))
    private void trackFocus(CallbackInfo ci) {
        if (canConsumeInput()) {
            TextInputTracker.setTextBoxFocused(true);
        }
    }
}
