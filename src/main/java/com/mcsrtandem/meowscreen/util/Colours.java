package com.mcsrtandem.meowscreen.util;

public class Colours {
    public static int parse(String colour) {
        return Integer.decode(colour) & 0xFFFFFF;
    }

    public static boolean isValid(String colour) {
        return colour != null && Integer.decode(colour) >>> 24 == 0;
    }

    public static String format(int red, int green, int blue) {
        return String.format("#%02X%02X%02X", red, green, blue);
    }
}
