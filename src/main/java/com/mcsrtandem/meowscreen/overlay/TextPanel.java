package com.mcsrtandem.meowscreen.overlay;

import com.mcsrtandem.meowscreen.overlay.layout.Position;
import com.mcsrtandem.meowscreen.overlay.layout.Rect;
import com.mojang.blaze3d.vertex.PoseStack;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.network.chat.FormattedText;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@RequiredArgsConstructor
public class TextPanel {
    private static final int PADDING = 5;
    private static final int COLUMN_GAP = 10;
    private static final int ROW_HEIGHT = 11;
    private static final int NOTE_HEIGHT = 8;
    private static final int MIN_NOTE_WIDTH = 160;
    private static final float SMALL = 0.75F;

    private final Font font = Minecraft.getInstance().font;
    private final List<List<Cell>> rows = new ArrayList<>();
    private final List<Piece> notes = new ArrayList<>();
    private final int background;

    private static int getHeight(Piece note) {
        return note.small ? NOTE_HEIGHT : ROW_HEIGHT;
    }

    public void addRow(List<Cell> cells) {
        rows.add(cells);
    }

    public void addNote(String text, int colour) {
        notes.add(new Piece(text, colour, true));
    }

    public void addWarning(String text, int colour) {
        notes.add(new Piece(text, colour, false));
    }

    public boolean isEmpty() {
        return rows.isEmpty() && notes.isEmpty();
    }

    public Rect render(Position position, int scale) {
        int[] columns = getColumnWidths();
        int tableWidth = Arrays.stream(columns).map(column -> column + COLUMN_GAP).sum() - COLUMN_GAP;
        List<Piece> lines = wrapNotes(Math.max(tableWidth, MIN_NOTE_WIDTH));
        int width = Math.max(tableWidth, lines.stream().mapToInt(this::getWidth).max().orElse(0)) + PADDING * 2;
        int height = rows.size() * ROW_HEIGHT + lines.stream().mapToInt(TextPanel::getHeight).sum() + PADDING * 2 - 3;
        Rect rect = position.place(width * scale, height * scale).round();

        PoseStack poseStack = new PoseStack();
        poseStack.translate(rect.getX(), rect.getY(), 0);
        poseStack.scale(scale, scale, 1);
        drawBackground(poseStack, width, height);

        int y = PADDING;
        for (List<Cell> row : rows) {
            int x = PADDING;
            for (int i = 0; i < row.size(); i++) {
                drawCell(poseStack, row.get(i), x, y);
                x += columns[i] + COLUMN_GAP;
            }

            y += ROW_HEIGHT;
        }

        for (Piece line : lines) {
            drawPiece(poseStack, line, PADDING, y - 1);
            y += getHeight(line);
        }

        return rect;
    }

    private void drawBackground(PoseStack poseStack, int width, int height) {
        GuiComponent.fill(poseStack, 1, 0, width - 1, height, background);
        GuiComponent.fill(poseStack, 0, 1, 1, height - 1, background);
        GuiComponent.fill(poseStack, width - 1, 1, width, height - 1, background);
    }

    private void drawCell(PoseStack poseStack, Cell cell, int x, int y) {
        for (Piece piece : cell.pieces) {
            drawPiece(poseStack, piece, x, y);
            x += getWidth(piece);
        }
    }

    private void drawPiece(PoseStack poseStack, Piece piece, int x, int y) {
        float size = piece.small ? SMALL : 1;
        poseStack.pushPose();
        poseStack.translate(x, y + 7 * (1 - size), 0);
        poseStack.scale(size, size, 1);
        font.draw(poseStack, piece.text, 0, 0, piece.colour);
        poseStack.popPose();
    }

    private int[] getColumnWidths() {
        int[] widths = new int[rows.stream().mapToInt(List::size).max().orElse(0)];
        for (List<Cell> row : rows) {
            for (int i = 0; i < row.size(); i++) {
                widths[i] = Math.max(widths[i], row.get(i).pieces.stream().mapToInt(this::getWidth).sum());
            }
        }

        return widths;
    }

    private int getWidth(Piece piece) {
        return (int) Math.ceil(font.width(piece.text) * (piece.small ? SMALL : 1));
    }

    private List<Piece> wrapNotes(int width) {
        List<Piece> lines = new ArrayList<>();
        for (Piece note : notes) {
            for (FormattedText line : font.split(FormattedText.of(note.text), (int) (width / (note.small ? SMALL : 1)))) {
                lines.add(new Piece(line.getString(), note.colour, note.small));
            }
        }

        return lines;
    }


    public static class Cell {
        private final List<Piece> pieces = new ArrayList<>();

        public Cell add(String text, int colour) {
            pieces.add(new Piece(text, colour, false));
            return this;
        }

        public Cell addSmall(String text, int colour) {
            pieces.add(new Piece(text, colour, true));
            return this;
        }
    }

    @Value
    private static class Piece {
        String text;
        int colour;
        boolean small;
    }
}
