package com.mcsrtandem.meowscreen.overlay.mirror;

import com.mcsrtandem.meowscreen.mode.Resizer;
import com.mcsrtandem.meowscreen.overlay.Overlay;
import com.mcsrtandem.meowscreen.overlay.layout.Area;
import com.mcsrtandem.meowscreen.overlay.layout.Position;
import com.mcsrtandem.meowscreen.overlay.layout.Rect;
import com.mcsrtandem.meowscreen.overlay.layout.Region;
import com.mcsrtandem.meowscreen.ui.Window;
import com.mojang.blaze3d.pipeline.RenderTarget;
import lombok.Getter;
import lombok.NoArgsConstructor;
import net.minecraft.util.Mth;

@Getter
@NoArgsConstructor
public class Mirror extends Overlay {
    private static final int MAX_PIXELS = 50;
    private static final int MAX_STEP = 20;

    private Area capture = new Area();
    private Area output = new Area();
    private Grid grid;

    public Mirror(String name, Area capture, Area output, Grid grid, String... modes) {
        super(name, modes);
        this.capture = capture;
        this.output = output;
        this.grid = grid;
    }

    private static void drawCapture(RenderTarget game, Rect source, Rect target) {
        Rect frame = Region.GAME.getRect();
        float left = (float) ((source.getX() - frame.getX()) / frame.getWidth());
        float right = (float) ((source.getRight() - frame.getX()) / frame.getWidth());
        float top = (float) (1 - (source.getY() - frame.getY()) / frame.getHeight());
        float bottom = (float) (1 - (source.getBottom() - frame.getY()) / frame.getHeight());

        game.bindRead();
        target.drawTexture(left, top, right, bottom);
        game.unbindRead();
    }

    @Override
    public Position getPosition() {
        return output;
    }

    @Override
    protected Position getDefaultPosition() {
        return new Position(output.getRegion(), 0.5, 0.5, 0, 0);
    }

    @Override
    public boolean isToggleable() {
        return false;
    }

    @Override
    public boolean isValid() {
        return super.isValid() && capture != null && capture.isValid();
    }

    @Override
    public void buildSettings(Window window) {
        output.setWidth(window.addSlider("Width", 0.05, 1, output.getWidth()));
        output.setHeight(window.addSlider("Height", 0.05, 1, output.getHeight()));

        int pixels = Mth.clamp(getPixels(), 1, MAX_PIXELS);
        int newPixels = window.addSlider("Pixels", 1, MAX_PIXELS, pixels);
        if (newPixels != pixels) {
            capture.setWidth(newPixels * 2);
        }

        if (grid != null) {
            buildGrid(window);
        }
    }

    private void buildGrid(Window window) {
        int max = Mth.clamp(getPixels(), 1, MAX_PIXELS);
        int bar = Mth.clamp(grid.getLabels(), 0, max);
        int newBar = window.addSlider("Bar", 0, max, bar);

        if (newBar != bar) {
            grid.setLabels(newBar);
        }

        grid.setStep(window.addSlider("Step", 1, MAX_STEP, grid.getStep()));
    }

    private int getPixels() {
        return (int) Math.round(Resizer.toPixels(capture.getWidth(), Region.GAME.getRect().getWidth()) / 2);
    }

    @Override
    protected Rect draw(RenderTarget game) {
        Rect source = capture.getRect();
        Rect target = output.getRect().round();
        if (source.isEmpty() || target.isEmpty()) {
            return null;
        }

        drawCapture(game, source, target);
        if (grid != null) {
            grid.render(target, (int) Math.round(source.getWidth()));
        }

        return target;
    }
}
