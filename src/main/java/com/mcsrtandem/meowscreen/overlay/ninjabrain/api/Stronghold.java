package com.mcsrtandem.meowscreen.overlay.ninjabrain.api;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
@Getter
public class Stronghold {
    private final PlayerPosition playerPosition = new PlayerPosition();
    private final List<EyeThrow> eyeThrows = new ArrayList<>();
    private final List<Prediction> predictions = new ArrayList<>();
    private String resultType = "NONE";

    @Getter
    public static class PlayerPosition {
        private double xInOverworld;
        private double zInOverworld;
        private double horizontalAngle;
        private boolean isInNether;
    }

    @Getter
    public static class EyeThrow {
        private double angleWithoutCorrection;
        private int correctionIncrements;
    }

    @Getter
    public static class Prediction {
        private int chunkX;
        private int chunkZ;
        private double certainty;
        private double overworldDistance;
    }
}
