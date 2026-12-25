package com.mcsrtandem.meowscreen.overlay.debug;

import com.mcsrtandem.meowscreen.overlay.Overlay;
import com.mcsrtandem.meowscreen.overlay.layout.Position;
import com.mcsrtandem.meowscreen.overlay.layout.Region;
import com.mcsrtandem.meowscreen.ui.Window;
import com.mcsrtandem.meowscreen.util.Colours;
import lombok.AccessLevel;
import lombok.Getter;

@Getter
public abstract class DebugOverlay extends Overlay {
    private static final int MAX_BORDER = 10;

    @Getter(AccessLevel.PROTECTED)
    private final transient Position defaultPosition;
    private final Position position = new Position();
    private int border = 2;
    private String borderColour = "#000000";

    protected DebugOverlay(String name, double x, double y) {
        super(name, "Thin", "Eyezoom", "Preemptive");
        defaultPosition = new Position(Region.SCREEN, x, y, 0, 0);
        resetPosition();
    }

    @Override
    public boolean isToggleable() {
        return false;
    }

    @Override
    public void buildSettings(Window window) {
        border = window.addSlider("Border", 0, MAX_BORDER, border);
        borderColour = window.addColour("Border colour", borderColour);
    }

    @Override
    public boolean isValid() {
        return super.isValid() && border >= 0 && border <= MAX_BORDER && Colours.isValid(borderColour);
    }
}
