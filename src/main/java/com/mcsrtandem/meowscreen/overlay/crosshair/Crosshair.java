package com.mcsrtandem.meowscreen.overlay.crosshair;

import com.mcsrtandem.meowscreen.util.Colours;
import com.mojang.blaze3d.platform.NativeImage;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class Crosshair {
    private static final int OPAQUE = 0xFF000000;

    private String preset = CrosshairPreset.DEFAULT;
    private String colour = "#53E53C";

    private static int getMiddle(CrosshairPreset shape) {
        return shape.getLength() + shape.getGap() + 1;
    }

    private static boolean isFilled(CrosshairPreset shape, int x, int y) {
        int distanceX = getDistance(shape, x);
        int distanceY = getDistance(shape, y);
        int distance = Math.max(distanceX, distanceY);

        if (distance == 0) {
            return shape.isDot() || shape.getGap() == 0;
        }

        return Math.min(distanceX, distanceY) == 0 && distance > shape.getGap() && distance <= shape.getGap() + shape.getLength();
    }

    private static boolean isEdge(CrosshairPreset shape, int x, int y) {
        for (int nearY = y - 1; nearY <= y + 1; nearY++) {
            for (int nearX = x - 1; nearX <= x + 1; nearX++) {
                if (isFilled(shape, nearX, nearY)) {
                    return true;
                }
            }
        }

        return false;
    }

    private static int getDistance(CrosshairPreset shape, int pixel) {
        int middle = getMiddle(shape);
        return Math.max(0, Math.max(middle - pixel, pixel - middle - shape.getThickness() + 1));
    }

    public boolean isValid() {
        return preset != null && Colours.isValid(colour);
    }

    public NativeImage paint() {
        CrosshairPreset shape = CrosshairPreset.get(preset);
        int size = 2 * getMiddle(shape) + shape.getThickness();
        int rgb = Colours.parse(colour);
        int fill = OPAQUE | (rgb & 0xFF) << 16 | rgb & 0xFF00 | rgb >> 16;
        NativeImage image = new NativeImage(size, size, true);

        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                if (isFilled(shape, x, y)) {
                    image.setPixelRGBA(x, y, fill);
                } else if (shape.isOutline() && isEdge(shape, x, y)) {
                    image.setPixelRGBA(x, y, OPAQUE);
                }
            }
        }

        return image;
    }
}
