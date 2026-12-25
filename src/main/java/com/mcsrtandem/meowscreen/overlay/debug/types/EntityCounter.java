package com.mcsrtandem.meowscreen.overlay.debug.types;

import com.mcsrtandem.meowscreen.overlay.debug.DebugInfo;
import com.mcsrtandem.meowscreen.overlay.debug.DebugText;

public class EntityCounter extends DebugText {
    public EntityCounter() {
        super("E counter", "#FFFFFF", 0.8, 0.3);
    }

    @Override
    protected String getText() {
        return DebugInfo.getEntityCount();
    }

    @Override
    protected String getWidestText() {
        return "0/00";
    }
}
