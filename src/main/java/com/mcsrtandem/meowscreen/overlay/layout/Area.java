package com.mcsrtandem.meowscreen.overlay.layout;

import com.mcsrtandem.meowscreen.mode.Resizer;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class Area extends Position {
    private double width = 1;
    private double height = 1;

    public Area(Region region, double x, double y, double width, double height) {
        super(region, x, y, 0, 0);
        this.width = width;
        this.height = height;
    }

    public Rect getRect() {
        Rect parent = getParent();
        return place(Math.min(parent.getWidth(), Resizer.toPixels(width, parent.getWidth())),
                Math.min(parent.getHeight(), Resizer.toPixels(height, parent.getHeight())));
    }
}
