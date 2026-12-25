package com.mcsrtandem.meowscreen.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.util.profiling.ProfileResults;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Minecraft.class)
public interface MinecraftAccessor {
    @Accessor
    ProfileResults getFpsPieResults();

    @Accessor
    String getDebugPath();
}
