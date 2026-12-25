package com.mcsrtandem.meowscreen.input;

import com.mcsrtandem.meowscreen.Meowscreen;
import com.mcsrtandem.meowscreen.mode.Resizer;
import com.mcsrtandem.meowscreen.overlay.Overlay;
import com.mojang.blaze3d.platform.InputConstants;

public class Hotkeys {
    public static void onInput(InputConstants.Key key) {
        if (TextInputTracker.isTyping()) {
            return;
        }

        for (Overlay overlay : Meowscreen.getConfig().getOverlays()) {
            if (overlay.isToggleable() && overlay.getKey().equals(key.getName())) {
                overlay.toggle();
            }
        }

        Resizer.onInput(key);
    }
}
