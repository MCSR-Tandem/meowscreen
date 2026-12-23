package com.mcsrtandem.meowscreen.mixin;

import com.mojang.blaze3d.platform.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Window.class)
public interface WindowAccessor {
    @Accessor
    void setFramebufferWidth(int width);

    @Accessor
    void setFramebufferHeight(int height);

    @Accessor
    void setActuallyFullscreen(boolean fullscreen);

    @Invoker
    void callRefreshFramebufferSize();
}
