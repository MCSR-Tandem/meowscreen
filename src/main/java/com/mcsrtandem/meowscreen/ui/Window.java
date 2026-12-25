package com.mcsrtandem.meowscreen.ui;

import com.mcsrtandem.meowscreen.input.Shortcuts;
import com.mcsrtandem.meowscreen.overlay.Overlay;
import com.mcsrtandem.meowscreen.overlay.layout.Rect;
import com.mcsrtandem.meowscreen.ui.widgets.*;
import com.mcsrtandem.meowscreen.ui.widgets.buttons.EntryButton;
import com.mcsrtandem.meowscreen.ui.widgets.buttons.FlatButton;
import com.mcsrtandem.meowscreen.ui.widgets.buttons.KeybindButton;
import com.mcsrtandem.meowscreen.ui.widgets.buttons.ToggleSwitch;
import com.mcsrtandem.meowscreen.ui.widgets.menu.ContextMenu;
import com.mcsrtandem.meowscreen.ui.widgets.menu.MenuAction;
import com.mcsrtandem.meowscreen.ui.widgets.menu.MenuOwner;
import com.mcsrtandem.meowscreen.ui.widgets.text.TextBox;
import com.mcsrtandem.meowscreen.util.Colours;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Supplier;

public abstract class Window extends AbstractContainerEventHandler {
    private static final int HEADER_HEIGHT = 17;
    private static final int SIDEBAR_WIDTH = 74;
    private static final int ENTRY_HEIGHT = 12;
    private static final int PADDING = 7;
    private static final int ROW_HEIGHT = 13;
    private static final int ROW_GAP = 3;
    private static final int COLUMN_GAP = 3;
    private static final int LABEL_WIDTH = 74;
    private static final int BUTTON_PADDING = 6;
    private static final int PREVIEW_HEIGHT = 64;
    private static final int MIN_HEIGHT = 200;

    private final Font font = Minecraft.getInstance().font;
    private final EntryButton closeButton = new EntryButton(HEADER_HEIGHT, HEADER_HEIGHT, "x");
    private final ScrollBar entryBar = new ScrollBar();
    private final ScrollBar rowBar = new ScrollBar();
    private final String title;
    private final int width;
    private final List<AbstractWidget> entries = new ArrayList<>();
    private final List<Row> rows = new ArrayList<>();
    private Map<String, AbstractWidget> widgets = new LinkedHashMap<>();
    private Map<String, AbstractWidget> previousWidgets = new LinkedHashMap<>();
    private String pageTitle = "";
    private boolean grouping;
    private ContextMenu menu;

    private int x;
    private int y;
    private int height;
    private int screenWidth;
    private int screenHeight;

    private boolean moving;
    private double grabX;
    private double grabY;

    protected Window(String title, int width) {
        this.title = title;
        this.width = width;
    }

    // i want hotswap in intellij forgive me
    protected abstract void build();

    public List<MenuAction> getOverlayActions(Overlay overlay) {
        return Collections.emptyList();
    }


    protected boolean addEntry(String text, boolean selected) {
        return addEntry(text, selected, Collections.emptyList());
    }

    protected boolean addEntry(String text, boolean selected, List<MenuAction> actions) {
        EntryButton entry = getWidget("entry " + entries.size() + " " + text, () -> new EntryButton(SIDEBAR_WIDTH, ENTRY_HEIGHT, text));
        entries.add(entry);
        entry.setSelected(selected);
        entry.setMenuActions(actions);

        if (selected) {
            pageTitle = text;
        }

        return entry.consumeClick();
    }

    protected void addEntryHeading(String text) {
        entries.add(new Label(SIDEBAR_WIDTH, ENTRY_HEIGHT, "", false));
        entries.add(new Label(SIDEBAR_WIDTH, ENTRY_HEIGHT, text, false));
    }

    public void startRow(String label) {
        rows.add(new Row(label));
        grouping = true;
    }

    public void endRow() {
        grouping = false;
    }

    public void addLabel(String text) {
        addWidget("label " + text, null, 0, () -> new Label(0, ROW_HEIGHT, text, false));
    }

    public void addError(String text) {
        rows.add(new Row(null));
        rows.get(rows.size() - 1).add(new Label(0, ROW_HEIGHT, text, true), 0);
    }

    public boolean addButton(String text) {
        return addFlatButton("button " + text, text).consumeClick();
    }

    public boolean addOption(String text, boolean value) {
        FlatButton button = addFlatButton("option " + text, text);
        boolean changed = button.consumeClick() != value;
        button.setSelected(changed);

        return changed;
    }

    private FlatButton addFlatButton(String name, String text) {
        return addWidget(name, "", font.width(text) + BUTTON_PADDING, () -> new FlatButton(0, ROW_HEIGHT, text));
    }

    public boolean addToggle(String label, boolean value) {
        return addWidget("toggle " + label, label, ToggleSwitch.WIDTH, () -> new ToggleSwitch(ROW_HEIGHT, label)).update(value);
    }

    public int addSlider(String label, int min, int max, int value) {
        return addWidget("slider " + label, label, 0, () -> new Slider(0, ROW_HEIGHT, label)).update(min, max, value);
    }

    public double addSlider(String label, double min, double max, double value) {
        return addWidget("slider " + label, label, 0, () -> new Slider(0, ROW_HEIGHT, label)).update(min, max, value);
    }

    public String addDropdown(String label, Map<String, String> options, String value) {
        return addWidget("dropdown " + label, label, 0, () -> new Dropdown(0, ROW_HEIGHT, label)).update(options, value);
    }

    public <E extends Enum<E>> E addDropdown(String label, E value) {
        Map<String, String> options = new LinkedHashMap<>();
        for (E option : value.getDeclaringClass().getEnumConstants()) {
            options.put(option.name(), option.toString());
        }

        return Enum.valueOf(value.getDeclaringClass(), addDropdown(label, options, value.name()));
    }

    public String addTextBox(String label, String value) {
        return addWidget("text " + label, label, 0, () -> new TextBox(0, ROW_HEIGHT, label)).update(value);
    }

    public String addKeybind(String label, String key) {
        return addWidget("keybind " + label, label, 0, () -> new KeybindButton(0, ROW_HEIGHT, label)).update(key);
    }

    public String addColour(String label, String colour) {
        int rgb = Colours.parse(colour);
        startRow(label);
        int red = addSlider("Red", 0, 255, rgb >> 16);
        int green = addSlider("Green", 0, 255, rgb >> 8 & 0xFF);
        int blue = addSlider("Blue", 0, 255, rgb & 0xFF);

        endRow();
        return Colours.format(red, green, blue);
    }

    public void addPreview(String label, Rect area, Consumer<RenderTarget> content) {
        addWidget("preview " + label, label, 0, () -> new Preview(0, PREVIEW_HEIGHT)).update(area, content);
    }


    private <T extends AbstractWidget> T addWidget(String name, String label, int fixedWidth, Supplier<T> factory) {
        if (!grouping) {
            rows.add(new Row(label));
        }

        Row row = rows.get(rows.size() - 1);
        T widget = getWidget(rows.size() + " " + row.widgets.size() + " " + name, factory);
        row.add(widget, fixedWidth);

        return widget;
    }

    @SuppressWarnings("unchecked")
    private <T extends AbstractWidget> T getWidget(String id, Supplier<T> factory) {
        T widget = (T) previousWidgets.get(id);
        if (widget == null) {
            widget = factory.get();
        }

        widgets.put(id, widget);
        return widget;
    }


    public boolean bindKey(String key) {
        for (AbstractWidget widget : widgets.values()) {
            if (widget instanceof KeybindButton && ((KeybindButton) widget).isListening()) {
                ((KeybindButton) widget).setKey(key);
                setFocused(null);
                return true;
            }
        }

        return false;
    }

    private Dropdown getOpenDropdown() {
        for (AbstractWidget widget : widgets.values()) {
            if (widget instanceof Dropdown && ((Dropdown) widget).isOpen()) {
                return (Dropdown) widget;
            }
        }

        return null;
    }

    public boolean closeMenu() {
        boolean wasOpen = menu != null;
        menu = null;
        return wasOpen;
    }

    public void openMenu(List<MenuAction> actions, double mouseX, double mouseY) {
        menu = actions.isEmpty() ? null : new ContextMenu(actions, (int) mouseX, (int) mouseY, screenWidth, screenHeight);
    }

    private MenuOwner getMenuOwner(double mouseX, double mouseY) {
        for (AbstractWidget widget : widgets.values()) {
            if (widget instanceof MenuOwner && widget.isMouseOver(mouseX, mouseY) && !((MenuOwner) widget).getMenuActions().isEmpty()) {
                return (MenuOwner) widget;
            }
        }

        return null;
    }


    protected boolean isEditing() {
        return getFocused() instanceof TextBox && ((TextBox) getFocused()).isEditing();
    }

    protected void undo() {
    }

    protected void redo() {
    }

    public void onClosed() {
    }


    public void render(PoseStack poseStack, int newScreenWidth, int newScreenHeight, int mouseX, int mouseY, float delta) {
        int menuMouseX = mouseX;
        int menuMouseY = mouseY;
        if (menu != null && menu.isMouseOver(mouseX, mouseY)) {
            mouseX = -1;
            mouseY = -1;
        }

        previousWidgets = widgets;
        widgets = new LinkedHashMap<>();
        entries.clear();
        rows.clear();
        build();
        int wantedHeight = HEADER_HEIGHT + rows.stream().mapToInt(row -> row.getHeight() + ROW_GAP).sum() + PADDING;

        height = Math.min(newScreenHeight, Math.max(MIN_HEIGHT, wantedHeight));
        updatePosition(newScreenWidth, newScreenHeight);

        Theme theme = Theme.getCurrent();
        int contentX = x + SIDEBAR_WIDTH + PADDING;

        fill(poseStack, x, y, x + SIDEBAR_WIDTH, y + height, theme.getTitle());
        fill(poseStack, x + SIDEBAR_WIDTH, y, x + width, y + height, theme.getBackground());
        font.draw(poseStack, title, x + PADDING - 1, y + 5, theme.getAccent());
        font.draw(poseStack, font.plainSubstrByWidth(pageTitle, x + width - HEADER_HEIGHT - contentX), contentX, y + 5, theme.getText());

        closeButton.x = x + width - HEADER_HEIGHT;
        closeButton.y = y;
        closeButton.render(poseStack, mouseX, mouseY, delta);

        renderEntries(poseStack, mouseX, mouseY, delta);

        Dropdown dropdown = getOpenDropdown();
        boolean covered = dropdown != null && dropdown.isOverList(mouseX, mouseY);
        renderRows(poseStack, covered ? -1 : mouseX, covered ? -1 : mouseY, delta);

        if (dropdown != null) {
            dropdown.renderList(poseStack, mouseX, mouseY);
        }

        if (menu != null) {
            menu.render(poseStack, menuMouseX, menuMouseY);
        }

        if (closeButton.consumeClick()) {
            WindowManager.close();
        }
    }

    private void updatePosition(int newScreenWidth, int newScreenHeight) {
        if (screenWidth != newScreenWidth || screenHeight != newScreenHeight) {
            screenWidth = newScreenWidth;
            screenHeight = newScreenHeight;
            x = (screenWidth - width) / 2;
            y = (screenHeight - height) / 2;
        }

        x = Mth.clamp(x, 0, Math.max(0, screenWidth - width));
        y = Mth.clamp(y, 0, Math.max(0, screenHeight - height));
    }

    private void renderRows(PoseStack poseStack, int mouseX, int mouseY, float delta) {
        int rowY = y + HEADER_HEIGHT;
        int space = height - HEADER_HEIGHT - PADDING;
        rowBar.update(rows.size(), getFittingRows(space));
        rowBar.place(x + width - ScrollBar.WIDTH - 1, rowY, space);
        rowBar.render(poseStack, mouseX, mouseY, delta);

        int bottom = rowY + space;
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            boolean shown = i >= rowBar.getFirst() && rowY + row.getHeight() <= bottom;
            row.widgets.forEach(widget -> widget.visible = shown);

            if (!shown) {
                bottom = i < rowBar.getFirst() ? bottom : rowY;
                continue;
            }

            int left = x + SIDEBAR_WIDTH + PADDING;
            if (row.label != null) {
                font.draw(poseStack, row.label, left, rowY + (ROW_HEIGHT - 8) / 2, Theme.getCurrent().getText());
                left += LABEL_WIDTH;
            }

            row.layOut(left, rowY, x + width - PADDING - left);
            for (AbstractWidget widget : row.widgets) {
                widget.render(poseStack, mouseX, mouseY, delta);
            }

            rowY += row.getHeight() + ROW_GAP;
        }
    }

    private int getFittingRows(int space) {
        int fitting = 0;
        for (int i = rows.size() - 1; i >= 0 && space >= rows.get(i).getHeight(); i--) {
            space -= rows.get(i).getHeight() + ROW_GAP;
            fitting++;
        }

        return Math.max(1, fitting);
    }

    private void renderEntries(PoseStack poseStack, int mouseX, int mouseY, float delta) {
        int shown = (height - HEADER_HEIGHT) / ENTRY_HEIGHT;
        entryBar.update(entries.size(), shown);
        entryBar.place(x + SIDEBAR_WIDTH - ScrollBar.WIDTH, y + HEADER_HEIGHT, shown * ENTRY_HEIGHT);
        entryBar.render(poseStack, mouseX, mouseY, delta);
        int firstEntry = entryBar.getFirst();

        for (int i = 0; i < entries.size(); i++) {
            AbstractWidget entry = entries.get(i);
            entry.visible = i >= firstEntry && i < firstEntry + shown;
            entry.setWidth(SIDEBAR_WIDTH - (entryBar.visible ? ScrollBar.WIDTH : 0));

            entry.x = entry instanceof Label ? x + PADDING - 1 : x;
            entry.y = y + HEADER_HEIGHT + (i - firstEntry) * ENTRY_HEIGHT;

            entry.render(poseStack, mouseX, mouseY, delta);
        }
    }


    @Override
    public List<? extends GuiEventListener> children() {
        List<AbstractWidget> children = new ArrayList<>(widgets.values());
        children.add(closeButton);
        children.add(0, entryBar);
        children.add(0, rowBar);

        Dropdown dropdown = getOpenDropdown();
        if (dropdown != null) {
            children.remove(dropdown);
            children.add(0, dropdown);
        }

        return children;
    }

    @Override
    public void setFocused(GuiEventListener listener) {
        super.setFocused(listener);
        for (AbstractWidget widget : widgets.values()) {
            if (widget instanceof TextBox) {
                ((TextBox) widget).setFocus(widget == listener);
            } else if (widget instanceof Dropdown && widget != listener) {
                ((Dropdown) widget).close();
            } else if (widget instanceof KeybindButton && widget != listener) {
                ((KeybindButton) widget).stopListening();
            }
        }
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (super.keyPressed(key, scanCode, modifiers)) {
            return true;
        }

        if (Shortcuts.isUndo(key, modifiers)) {
            undo();
        } else if (Shortcuts.isRedo(key, modifiers)) {
            redo();
        } else {
            return false;
        }

        return true;
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        moving = false;
        if (menu != null && menu.isMouseOver(mouseX, mouseY)) {
            menu.click(mouseY);
            menu = null;
            return true;
        }

        menu = null;
        Dropdown dropdown = getOpenDropdown();
        boolean covered = dropdown != null && dropdown.isOverList(mouseX, mouseY);
        MenuOwner owner = button == GLFW.GLFW_MOUSE_BUTTON_RIGHT && !covered ? getMenuOwner(mouseX, mouseY) : null;
        boolean handled = super.mouseClicked(mouseX, mouseY, button);

        if (!handled) {
            setFocused(null);
        }

        if (owner != null) {
            openMenu(owner.getMenuActions(), mouseX, mouseY);
        }

        if (handled || owner != null) {
            return true;
        }

        if (!isMouseOver(mouseX, mouseY)) {
            return false;
        }

        moving = mouseY < y + HEADER_HEIGHT;
        grabX = mouseX - x;
        grabY = mouseY - y;

        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        menu = null;
        Dropdown dropdown = getOpenDropdown();
        if (dropdown != null) {
            return dropdown.mouseScrolled(mouseX, mouseY, amount);
        }

        if (isMouseOver(mouseX, mouseY) && mouseX < x + SIDEBAR_WIDTH) {
            entryBar.scroll(-(int) Math.signum(amount));
            return true;
        }

        if (super.mouseScrolled(mouseX, mouseY, amount)) {
            return true;
        }

        rowBar.scroll(-(int) Math.signum(amount));
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (moving) {
            x = (int) (mouseX - grabX);
            y = (int) (mouseY - grabY);
            return true;
        }

        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }


    private static class Row {
        private final String label;
        private final List<AbstractWidget> widgets = new ArrayList<>();
        private final List<Integer> fixedWidths = new ArrayList<>();

        private Row(String label) {
            this.label = label;
        }

        private void add(AbstractWidget widget, int fixedWidth) {
            widgets.add(widget);
            fixedWidths.add(fixedWidth);
        }

        private int getHeight() {
            return widgets.stream().mapToInt(AbstractWidget::getHeight).max().orElse(ROW_HEIGHT);
        }

        private void layOut(int left, int top, int available) {
            int space = available - COLUMN_GAP * (widgets.size() - 1);
            int fixed = fixedWidths.stream().mapToInt(Integer::intValue).sum();
            int flexible = (int) fixedWidths.stream().filter(fixedWidth -> fixedWidth == 0).count();

            for (int i = 0; i < widgets.size(); i++) {
                int width = fixed > space ? space / widgets.size() : fixedWidths.get(i) == 0 ? (space - fixed) / flexible : fixedWidths.get(i);
                AbstractWidget widget = widgets.get(i);

                widget.x = left;
                widget.y = top;
                widget.setWidth(width);

                left += width + COLUMN_GAP;
            }
        }
    }
}
