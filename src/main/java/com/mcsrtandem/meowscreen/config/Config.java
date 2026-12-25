package com.mcsrtandem.meowscreen.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mcsrtandem.meowscreen.mode.Mode;
import com.mcsrtandem.meowscreen.overlay.Overlay;
import com.mcsrtandem.meowscreen.overlay.crosshair.CrosshairOverlay;
import com.mcsrtandem.meowscreen.overlay.debug.types.EntityCounter;
import com.mcsrtandem.meowscreen.overlay.debug.types.PieChart;
import com.mcsrtandem.meowscreen.overlay.debug.types.percent.BlockEntityPercentage;
import com.mcsrtandem.meowscreen.overlay.debug.types.percent.UnspecifiedPercentage;
import com.mcsrtandem.meowscreen.overlay.image.ImageOverlay;
import com.mcsrtandem.meowscreen.overlay.layout.Area;
import com.mcsrtandem.meowscreen.overlay.layout.Region;
import com.mcsrtandem.meowscreen.overlay.mirror.Grid;
import com.mcsrtandem.meowscreen.overlay.mirror.Mirror;
import com.mcsrtandem.meowscreen.overlay.ninjabrain.NinjabrainOverlay;
import com.mcsrtandem.meowscreen.ui.Theme;
import com.mojang.blaze3d.platform.InputConstants;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Getter
public class Config {
    static final Gson GSON = new GsonBuilder().serializeNulls().create();
    private static final int COPY_DISTANCE = 20;
    private final List<Mode> modes = Arrays.asList(
            new Mode("Thin", 384, 1),
            new Mode("Wide", 1, 0.25),
            new Mode("Eyezoom", 384, 16384),
            new Mode("Preemptive", 384, 16384)
    );
    private final Mirror eyeZoom = new Mirror("Eye zoom", new Area(Region.GAME, 0.5, 0.5, 30, 1300), new Area(Region.LEFT, 0.5, 0.5, 0.8, 0.75), new Grid(), "Eyezoom");
    private final EntityCounter entityCounter = new EntityCounter();
    private final PieChart pieChart = new PieChart();
    private final BlockEntityPercentage blockEntities = new BlockEntityPercentage();
    private final UnspecifiedPercentage unspecified = new UnspecifiedPercentage();
    private final CrosshairOverlay oneShot = new CrosshairOverlay();
    private final List<ImageOverlay> images = new ArrayList<>();
    private final NinjabrainOverlay ninjabrain = new NinjabrainOverlay();
    @Setter
    private String theme = Theme.getDefault().getFileName();
    @Setter
    private double sensitivity = 1;
    @Setter
    private boolean borderless;

    public boolean isValid() {
        modes.forEach(mode -> InputConstants.getKey(mode.getKey()));
        getOverlays().forEach(overlay -> InputConstants.getKey(overlay.getKey()));
        return theme != null && getOverlays().stream().allMatch(Overlay::isValid);
    }

    public List<Overlay> getMirrors() {
        return Arrays.asList(eyeZoom, entityCounter, pieChart, blockEntities, unspecified);
    }

    public List<Overlay> getOverlays() {
        List<Overlay> overlays = new ArrayList<>(getMirrors());
        overlays.add(oneShot);
        overlays.addAll(images);
        overlays.add(ninjabrain);

        return overlays;
    }


    public boolean isRemovable(Overlay overlay) {
        return images.contains(overlay);
    }

    public ImageOverlay duplicate(Overlay image) {
        ImageOverlay copy = GSON.fromJson(GSON.toJson(image), ImageOverlay.class);
        copy.setName(image.getName() + " copy");
        copy.getPosition().shift(COPY_DISTANCE, COPY_DISTANCE);
        images.add(images.indexOf(image) + 1, copy);

        return copy;
    }

    public void remove(Overlay overlay) {
        images.remove(overlay);
        overlay.close();
    }
}
