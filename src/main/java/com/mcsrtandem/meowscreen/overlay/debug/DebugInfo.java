package com.mcsrtandem.meowscreen.overlay.debug;

import com.mcsrtandem.meowscreen.mixin.MinecraftAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.util.profiling.ProfileResults;
import net.minecraft.util.profiling.ResultField;

import java.util.Collections;
import java.util.List;

public class DebugInfo {
    public static String getEntityCount() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || !minecraft.options.renderDebug || minecraft.options.hideGui) {
            return null;
        }

        String statistics = minecraft.levelRenderer.getEntityStatistics();
        return statistics.substring(statistics.indexOf(' ') + 1, statistics.indexOf(','));
    }

    public static List<ResultField> getPieSlices() {
        MinecraftAccessor minecraft = (MinecraftAccessor) Minecraft.getInstance();
        ProfileResults results = minecraft.getFpsPieResults();
        if (results == null) {
            return Collections.emptyList();
        }

        List<ResultField> slices = results.getTimes(minecraft.getDebugPath());
        return slices.isEmpty() ? slices : slices.subList(1, slices.size());
    }
}
