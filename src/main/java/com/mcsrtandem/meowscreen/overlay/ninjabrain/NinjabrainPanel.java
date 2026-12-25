package com.mcsrtandem.meowscreen.overlay.ninjabrain;

import com.mcsrtandem.meowscreen.overlay.TextPanel;
import com.mcsrtandem.meowscreen.overlay.ninjabrain.api.Boat;
import com.mcsrtandem.meowscreen.overlay.ninjabrain.api.InformationMessages;
import com.mcsrtandem.meowscreen.overlay.ninjabrain.api.Stronghold;
import com.mcsrtandem.meowscreen.overlay.ninjabrain.api.Stronghold.EyeThrow;
import com.mcsrtandem.meowscreen.overlay.ninjabrain.api.Stronghold.PlayerPosition;
import com.mcsrtandem.meowscreen.overlay.ninjabrain.api.Stronghold.Prediction;
import net.minecraft.util.Mth;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.stream.Collectors;

public class NinjabrainPanel extends TextPanel {
    private static final int TEXT = 0xFFFFFFFF;
    private static final int MUTED = 0xFF8C8C8C;
    private static final int NOTE = 0xFFAAAAAA;
    private static final int NEGATIVE = 0xFFCC6E72;
    private static final int POSITIVE = 0xFF75CC6C;
    private static final int ERROR = 0xFFF73333;

    private final NinjabrainOverlay settings;

    public NinjabrainPanel(NinjabrainOverlay settings) {
        super((int) Math.round(settings.getOpacity() * 255) << 24);
        this.settings = settings;
    }

    private static Cell createThrow(EyeThrow eyeThrow) {
        Cell angle = new Cell().add(format("%.2f", eyeThrow.getAngleWithoutCorrection()), MUTED);
        int increments = eyeThrow.getCorrectionIncrements();
        return increments == 0 ? angle : angle.addSmall(format(" %+d", increments), increments > 0 ? POSITIVE : NEGATIVE);
    }

    private static Cell createCoords(int x, int z) {
        return new Cell().add("(", TEXT).add(String.valueOf(x), getCoordColour(x)).add(", ", TEXT)
                .add(String.valueOf(z), getCoordColour(z)).add(")", TEXT);
    }

    private static int getCoordColour(int value) {
        return value < 0 ? NEGATIVE : TEXT;
    }

    private static int getScoreColour(double score) {
        return 0xFF000000 | Mth.hsvToRgb((float) Mth.clamp(score, 0, 1) / 3, 0.75F, 1);
    }

    private static String format(String text, Object... values) {
        return String.format(Locale.ROOT, text, values);
    }

    public void addLostConnection() {
        addWarning("Can't connect to Ninbot", ERROR);
    }

    public void addStronghold(Stronghold stronghold) {
        if (stronghold.getResultType().equals("FAILED")) {
            addNote("Could not determine the stronghold chunk", ERROR);
        }

        if (stronghold.getPredictions().isEmpty() || settings.getColumns().isEmpty()) {
            return;
        }

        addColumns(column -> new Cell().add(getHeader(column), MUTED));
        stronghold.getPredictions().stream().limit(settings.getPredictions())
                .forEach(prediction -> addColumns(column -> createCell(column, prediction, stronghold.getPlayerPosition())));
        if (settings.isThrowsShown() && settings.getColumns().contains(Column.ANGLE)) {
            stronghold.getEyeThrows().forEach(eyeThrow -> addColumns(column -> column == Column.ANGLE ? createThrow(eyeThrow) : new Cell()));
        }
    }

    public void addBoat(Boat boat) {
        if (boat.getBoatState().equals("ERROR")) {
            addNote("Boat failed", ERROR);
        } else if (boat.getBoatState().equals("MEASURING")) {
            addNote("Measuring boat", NOTE);
        }
    }

    public void addMessages(InformationMessages messages) {
        messages.getInformationMessages().forEach(message -> addNote(message.getMessage(), NOTE));
    }

    private void addColumns(Function<Column, Cell> factory) {
        List<Cell> cells = Arrays.stream(Column.values()).filter(settings.getColumns()::contains).map(factory).collect(Collectors.toList());
        addRow(cells);
    }

    private String getHeader(Column column) {
        return column == Column.LOCATION && settings.getLocation() == LocationFormat.CHUNK ? "Chunk" : column.toString();
    }

    private Cell createCell(Column column, Prediction prediction, PlayerPosition player) {
        int chunkX = prediction.getChunkX();
        int chunkZ = prediction.getChunkZ();

        switch (column) {
            case LOCATION:
                return createCoords(settings.getLocation().fromChunk(chunkX), settings.getLocation().fromChunk(chunkZ));
            case CERTAINTY:
                return new Cell().add(format("%.1f%%", prediction.getCertainty() * 100), getScoreColour(prediction.getCertainty()));
            case DISTANCE:
                return new Cell().add(format("%.0f", prediction.getOverworldDistance() / (player.isInNether() ? 8 : 1)), TEXT);
            case NETHER:
                return createCoords(chunkX * 2, chunkZ * 2);
            default:
                return createAngle(LocationFormat.CENTER.fromChunk(chunkX), LocationFormat.CENTER.fromChunk(chunkZ), player);
        }
    }

    private Cell createAngle(int x, int z, PlayerPosition player) {
        double angle = Math.toDegrees(Math.atan2(player.getXInOverworld() - x, z - player.getZInOverworld()));
        double turn = Mth.wrapDegrees(angle - player.getHorizontalAngle());
        return new Cell().add(format("%.2f", angle), TEXT)
                .addSmall(settings.getTurn().format(turn), getScoreColour(1 - Math.abs(turn) / 180));
    }
}
