package com.mcsrtandem.meowscreen.overlay.ninjabrain;

import com.google.gson.annotations.SerializedName;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum Column {
    @SerializedName("location") LOCATION("Location"),
    @SerializedName("certainty") CERTAINTY("%"),
    @SerializedName("distance") DISTANCE("Dist."),
    @SerializedName("nether") NETHER("Nether"),
    @SerializedName("angle") ANGLE("Angle");

    private final String label;

    @Override
    public String toString() {
        return label;
    }
}
