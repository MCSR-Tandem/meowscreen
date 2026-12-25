package com.mcsrtandem.meowscreen.mixin;

import com.mcsrtandem.meowscreen.input.SensitivityScaler;
import com.mcsrtandem.meowscreen.mode.Resizer;
import com.mcsrtandem.meowscreen.ui.WindowManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Unique
    private final SensitivityScaler scalerX = new SensitivityScaler();
    @Unique
    private final SensitivityScaler scalerY = new SensitivityScaler();
    @Shadow
    @Final
    private Minecraft minecraft;
    @Shadow
    private boolean mouseGrabbed;
    @Shadow
    private double accumulatedDX;
    @Shadow
    private double accumulatedDY;


    @Inject(method = "turnPlayer", at = @At("HEAD"))
    private void scaleMovement(CallbackInfo ci) {
        accumulatedDX = scalerX.scale(accumulatedDX);
        accumulatedDY = scalerY.scale(accumulatedDY);
    }

    @ModifyVariable(method = "onMove", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private double scaleX(double x) {
        if (mouseGrabbed || !Resizer.isActive()) {
            return x;
        }

        double center = minecraft.getWindow().getScreenWidth() / 2.0;
        return (x - center) * Resizer.getRealWidth() / Resizer.getWidth() + center;
    }

    @ModifyVariable(method = "onMove", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private double scaleY(double y) {
        if (mouseGrabbed || !Resizer.isActive()) {
            return y;
        }

        double center = minecraft.getWindow().getScreenHeight() / 2.0;
        return (y - center) * Resizer.getRealHeight() / Resizer.getHeight() + center;
    }


    @Inject(method = "onPress", at = @At("HEAD"), cancellable = true)
    private void onButton(long window, int button, int action, int modifiers, CallbackInfo ci) {
        if (WindowManager.onMouseButton(button, action)) {
            ci.cancel();
        }
    }

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void onScroll(long window, double x, double y, CallbackInfo ci) {
        if (WindowManager.onScroll(y)) {
            ci.cancel();
        }
    }

    @Inject(method = "grabMouse", at = @At("HEAD"), cancellable = true)
    private void blockWhileOpen(CallbackInfo ci) {
        if (WindowManager.isOpen()) {
            ci.cancel();
        }
    }
}
