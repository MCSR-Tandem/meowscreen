package com.mcsrtandem.meowscreen.overlay.crosshair;

import com.mcsrtandem.meowscreen.overlay.TextureOverlay;
import com.mcsrtandem.meowscreen.ui.Window;
import com.mojang.blaze3d.platform.NativeImage;

public class CrosshairOverlay extends TextureOverlay {
    private Crosshair crosshair = new Crosshair();

    public CrosshairOverlay() {
        super("One-shot");
    }

    @Override
    public void buildSettings(Window window) {
        String preset = window.addDropdown("Preset", CrosshairPreset.getNames(), CrosshairPreset.get(crosshair.getPreset()).getFileName());
        String colour = window.addColour("Colour", crosshair.getColour());
        crosshair = new Crosshair(preset, colour);
        buildOpacity(window);
        buildPreview(window);
    }

    @Override
    public boolean isValid() {
        return super.isValid() && crosshair != null && crosshair.isValid();
    }

    @Override
    protected Object getSource() {
        return crosshair;
    }

    @Override
    protected NativeImage loadImage() {
        return crosshair.paint();
    }
}
