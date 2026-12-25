package com.mcsrtandem.meowscreen.overlay;

import com.mcsrtandem.meowscreen.mode.Resizer;
import com.mcsrtandem.meowscreen.overlay.layout.Position;
import com.mcsrtandem.meowscreen.overlay.layout.Rect;
import com.mcsrtandem.meowscreen.ui.Window;
import com.mojang.blaze3d.pipeline.RenderTarget;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.minecraft.util.Mth;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@NoArgsConstructor
public abstract class Overlay {
    private final Set<String> modes = new LinkedHashSet<>();
    @Setter
    private String name = "";
    @Setter
    private String key = "key.keyboard.unknown";
    private transient Rect bounds;
    private transient boolean hidden;

    protected Overlay(String name, String... modes) {
        this.name = name;
        this.modes.addAll(Arrays.asList(modes));
    }

    public boolean isShownIn(String mode) {
        return modes.contains(mode);
    }

    public void setShownIn(String mode, boolean shown) {
        if (shown) {
            modes.add(mode);
        } else {
            modes.remove(mode);
        }
    }

    public boolean isToggleable() {
        return true;
    }

    public void toggle() {
        hidden = !hidden;
    }

    public boolean isVisible() {
        return !hidden && isShownIn(Resizer.getModeName());
    }

    public boolean isOnScreen() {
        return bounds != null && isVisible();
    }


    public void buildPosition(Window window) {
        if (!isOnScreen()) {
            return;
        }

        Rect parent = getPosition().getParent();
        int maxX = (int) Math.max(0, parent.getWidth() - bounds.getWidth());
        int maxY = (int) Math.max(0, parent.getHeight() - bounds.getHeight());
        int x = Mth.clamp((int) Math.round(bounds.getX() - parent.getX()), 0, maxX);
        int y = Mth.clamp((int) Math.round(bounds.getY() - parent.getY()), 0, maxY);

        window.startRow("Position");
        int newX = window.addSlider("X", 0, maxX, x);
        int newY = window.addSlider("Y", 0, maxY, y);
        boolean centered = window.addButton("Center");

        window.endRow();
        if (centered) {
            getPosition().center();
        } else if (newX != x || newY != y) {
            getPosition().moveTo(new Rect(parent.getX() + newX, parent.getY() + newY, bounds.getWidth(), bounds.getHeight()));
        }
    }

    public void render(RenderTarget game) {
        bounds = draw(game);
    }

    public boolean isValid() {
        return name != null && modes != null && getPosition() != null && getPosition().isValid();
    }

    public void resetPosition() {
        getPosition().copy(getDefaultPosition());
    }

    public void close() {
    }


    public abstract Position getPosition();

    protected abstract Position getDefaultPosition();

    public abstract void buildSettings(Window window);

    protected abstract Rect draw(RenderTarget game);
}
