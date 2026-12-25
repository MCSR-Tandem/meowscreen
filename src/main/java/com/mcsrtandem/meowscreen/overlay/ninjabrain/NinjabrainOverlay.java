package com.mcsrtandem.meowscreen.overlay.ninjabrain;

import com.google.gson.Gson;
import com.mcsrtandem.meowscreen.mode.Mode;
import com.mcsrtandem.meowscreen.overlay.Overlay;
import com.mcsrtandem.meowscreen.overlay.layout.Position;
import com.mcsrtandem.meowscreen.overlay.layout.Rect;
import com.mcsrtandem.meowscreen.overlay.layout.Region;
import com.mcsrtandem.meowscreen.overlay.ninjabrain.api.Boat;
import com.mcsrtandem.meowscreen.overlay.ninjabrain.api.InformationMessages;
import com.mcsrtandem.meowscreen.overlay.ninjabrain.api.NinjabrainClient;
import com.mcsrtandem.meowscreen.overlay.ninjabrain.api.Stronghold;
import com.mcsrtandem.meowscreen.ui.Window;
import com.mcsrtandem.meowscreen.ui.WindowManager;
import com.mojang.blaze3d.pipeline.RenderTarget;
import lombok.AccessLevel;
import lombok.Getter;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

@Getter
public class NinjabrainOverlay extends Overlay {
    private static final String URL = "http://127.0.0.1:52533";
    private static final int MAX_SCALE = 8;
    private static final int MAX_PREDICTIONS = 5;
    private static final Stronghold SAMPLE = new Gson().fromJson("{resultType: 'TRIANGULATION',"
            + "playerPosition: {xInOverworld: 193.22, zInOverworld: -236.39, horizontalAngle: -140},"
            + "eyeThrows: [{angleWithoutCorrection: -148.59, correctionIncrements: -4}],"
            + "predictions: [{chunkX: 81, chunkZ: -129, certainty: 0.72, overworldDistance: 2132},"
            + "{chunkX: 70, chunkZ: -111, certainty: 0.15, overworldDistance: 1794}, {chunkX: 76, chunkZ: -121, certainty: 0.08, overworldDistance: 1982},"
            + "{chunkX: 65, chunkZ: -103, certainty: 0.04, overworldDistance: 1644}, {chunkX: 86, chunkZ: -137, certainty: 0.01, overworldDistance: 2283}]}", Stronghold.class);

    private final Position position = getDefaultPosition();
    private final Set<Column> columns = new LinkedHashSet<>(Arrays.asList(Column.values()));
    private int scale = 2;
    private double opacity = 0.6;
    private int predictions = 1;
    private LocationFormat location = LocationFormat.CENTER;
    private TurnFormat turn = TurnFormat.ARROW;
    private boolean throwsShown = true;
    private boolean messagesShown = true;

    @Getter(AccessLevel.NONE)
    private transient NinjabrainClient client;

    public NinjabrainOverlay() {
        super("Ninbot", Mode.NORMAL, "Thin", "Wide", "Eyezoom", "Preemptive");
    }

    @Override
    protected Position getDefaultPosition() {
        return new Position(Region.SCREEN, 0, 1, 10, -10);
    }

    @Override
    public void buildSettings(Window window) {
        scale = window.addSlider("Size", 1, MAX_SCALE, scale);
        opacity = Math.min(1, window.addSlider("Opacity", 0.01, 1, opacity));
        predictions = window.addSlider("Predictions", 1, MAX_PREDICTIONS, predictions);
        location = window.addDropdown("Location", location);
        turn = window.addDropdown("Turn", turn);

        window.startRow("Extras");
        throwsShown = window.addOption("Eye throws", throwsShown);
        messagesShown = window.addOption("Messages", messagesShown);

        window.startRow("Columns");

        for (Column column : Column.values()) {
            if (window.addOption(column.toString(), columns.contains(column))) {
                columns.add(column);
            } else {
                columns.remove(column);
            }
        }

        window.endRow();
    }

    @Override
    public boolean isValid() {
        return super.isValid() && location != null && turn != null && columns != null && scale > 0 && predictions > 0 && opacity >= 0 && opacity <= 1;
    }

    @Override
    protected Rect draw(RenderTarget game) {
        if (client == null) {
            client = new NinjabrainClient(URL);
        }

        Stronghold stronghold = client.getStronghold().getLatest();
        if (WindowManager.isOpen() && (stronghold == null || stronghold.getPredictions().isEmpty())) {
            stronghold = SAMPLE;
        }

        NinjabrainPanel panel = new NinjabrainPanel(this);
        if (client.getStronghold().isLost()) {
            panel.addLostConnection();
        }

        if (stronghold != null) {
            panel.addStronghold(stronghold);
        }

        Boat boat = client.getBoat().getLatest();
        if (boat != null) {
            panel.addBoat(boat);
        }

        InformationMessages messages = client.getMessages().getLatest();
        if (messages != null && messagesShown) {
            panel.addMessages(messages);
        }

        return panel.isEmpty() ? null : panel.render(position, scale);
    }
}
