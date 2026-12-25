package com.mcsrtandem.meowscreen.overlay.debug.types.percent;

import com.mcsrtandem.meowscreen.overlay.debug.DebugInfo;
import com.mcsrtandem.meowscreen.overlay.debug.DebugText;
import net.minecraft.util.profiling.ResultField;

public abstract class SlicePercentage extends DebugText {
    private final transient String slice;

    protected SlicePercentage(String name, String slice, String colour, double x, double y) {
        super(name, colour, x, y);
        this.slice = slice;
    }

    @Override
    protected String getText() {
        for (ResultField field : DebugInfo.getPieSlices()) {
            if (field.name.equals(slice)) {
                return String.valueOf((int) field.percentage);
            }
        }

        return null;
    }

    @Override
    protected String getWidestText() {
        return "00";
    }

    @Override
    protected int getIndent(int freeWidth) {
        return freeWidth;
    }
}
