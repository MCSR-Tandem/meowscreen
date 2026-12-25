package com.mcsrtandem.meowscreen.overlay.ninjabrain;

import com.google.gson.annotations.SerializedName;
import lombok.RequiredArgsConstructor;

import java.util.Locale;

@RequiredArgsConstructor
public enum TurnFormat {
    @SerializedName("arrow") ARROW("Arrow", " <- %.1f", " -> %.1f"),
    @SerializedName("letter") LETTER("Letter", " L %.1f  ", "   %.1f R"),
    @SerializedName("sign") SIGN("Plus/minus", " -%.1f", " +%.1f"),
    @SerializedName("off") OFF("Off", "", "");

    private final String label;
    private final String left;
    private final String right;

    public String format(double turn) {
        return String.format(Locale.ROOT, turn < 0 ? left : right, Math.abs(turn));
    }

    @Override
    public String toString() {
        return label;
    }
}
