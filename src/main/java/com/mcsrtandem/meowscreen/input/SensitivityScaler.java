package com.mcsrtandem.meowscreen.input;

import com.mcsrtandem.meowscreen.Meowscreen;
import com.mcsrtandem.meowscreen.mode.Mode;
import com.mcsrtandem.meowscreen.mode.Resizer;

public class SensitivityScaler {
    private double multiplier = 1;
    private double remainder;

    public static double getMultiplier() {
        Mode mode = Resizer.getMode();
        if (mode != null && mode.getSensitivity() != null) {
            return mode.getSensitivity();
        }

        return Meowscreen.getConfig().getSensitivity();
    }

    public double scale(double movement) {
        double newMultiplier = getMultiplier();
        if (newMultiplier != multiplier) {
            multiplier = newMultiplier;
            remainder = 0;
        }

        if (multiplier == 1) {
            return movement;
        }

        double exact = movement * multiplier + remainder;
        double rounded = Math.rint(exact);
        remainder = exact - rounded;

        return rounded;
    }
}
