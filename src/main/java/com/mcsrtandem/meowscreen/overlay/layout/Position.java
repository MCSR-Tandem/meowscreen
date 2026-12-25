package com.mcsrtandem.meowscreen.overlay.layout;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import net.minecraft.util.Mth;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Position {
    private Region region = Region.SCREEN;
    private double x;
    private double y;
    private int offsetX;
    private int offsetY;

    private static double getFraction(double distance, double space) {
        return space <= 0 ? 0 : Mth.clamp(distance / space, 0, 1);
    }

    public Rect place(double width, double height) {
        Rect parent = getParent();
        return new Rect(parent.getX() + (parent.getWidth() - width) * x + offsetX,
                parent.getY() + (parent.getHeight() - height) * y + offsetY, width, height);
    }

    public void moveTo(Rect rect) {
        Rect parent = getParent();
        x = getFraction(rect.getX() - parent.getX(), parent.getWidth() - rect.getWidth());
        y = getFraction(rect.getY() - parent.getY(), parent.getHeight() - rect.getHeight());
        offsetX = 0;
        offsetY = 0;
    }

    public void copy(Position other) {
        region = other.region;
        x = other.x;
        y = other.y;
        offsetX = other.offsetX;
        offsetY = other.offsetY;
    }

    public void center() {
        x = 0.5;
        y = 0.5;
        offsetX = 0;
        offsetY = 0;
    }

    public void shift(int distanceX, int distanceY) {
        offsetX += distanceX;
        offsetY += distanceY;
    }

    public boolean isValid() {
        return region != null;
    }

    public Rect getParent() {
        return region.getRect();
    }
}
