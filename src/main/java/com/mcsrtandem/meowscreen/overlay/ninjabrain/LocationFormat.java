package com.mcsrtandem.meowscreen.overlay.ninjabrain;

import com.google.gson.annotations.SerializedName;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum LocationFormat {
    @SerializedName("corner") CORNER("(4, 4)", 16, 4),
    @SerializedName("center") CENTER("(8, 8)", 16, 8),
    @SerializedName("chunk") CHUNK("Chunk", 1, 0);

    private final String label;
    private final int size;
    private final int offset;

    public int fromChunk(int chunk) {
        return chunk * size + offset;
    }

    @Override
    public String toString() {
        return label;
    }
}
