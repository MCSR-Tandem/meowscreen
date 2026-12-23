package com.mcsrtandem.meowscreen.ui;

import com.mcsrtandem.meowscreen.ui.widgets.Dropdown;
import com.mcsrtandem.meowscreen.ui.widgets.Label;
import com.mcsrtandem.meowscreen.ui.widgets.Slider;
import com.mcsrtandem.meowscreen.ui.widgets.buttons.FlatButton;
import com.mcsrtandem.meowscreen.ui.widgets.buttons.KeybindButton;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public abstract class Window extends AbstractContainerEventHandler {
    private static final int TITLE_HEIGHT = 12;
    private static final int PADDING = 4;
    private static final int ROW_HEIGHT = 12;
    private static final int ROW_GAP = 2;
    private static final int TEXT_OFFSET = 2;
    private static final int LABEL_WIDTH = 64;

    private final Font font = Minecraft.getInstance().font;
    private final FlatButton closeButton = new FlatButton(TITLE_HEIGHT, TITLE_HEIGHT, "x");
    private final String title;
    private final int width;
    private final List<Row> rows = new ArrayList<>();
    private Map<String, FlatButton> tabs = new LinkedHashMap<>();
    private Map<String, FlatButton> previousTabs = new LinkedHashMap<>();
    private String selectedTab;
    private Map<String, AbstractWidget> widgets = new LinkedHashMap<>();
    private Map<String, AbstractWidget> previousWidgets = new LinkedHashMap<>();
    private boolean grouping;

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

    protected boolean addTab(String name) {
        FlatButton button = previousTabs.get(name);
        if (button == null) {
            button = new FlatButton(0, ROW_HEIGHT, name);
        }

        tabs.put(name, button);
        if (selectedTab == null) {
            selectedTab = name;
        }

        button.setSelected(name.equals(selectedTab));
        return name.equals(selectedTab);
    }

    protected void startRow(String label) {
        rows.add(new Row(label));
        grouping = true;
    }

    protected void endRow() {
        grouping = false;
    }

    protected void addLabel(String text) {
        addWidget("label " + text, null, () -> new Label(0, ROW_HEIGHT, text));
    }

    protected boolean addButton(String text) {
        return addWidget("button " + text, null, () -> new FlatButton(0, ROW_HEIGHT, text)).consumeClick();
    }

    protected double addSlider(String label, double min, double max, double value) {
        return addWidget("slider " + label, label, () -> new Slider(font, 0, ROW_HEIGHT, label)).update(min, max, value);
    }

    protected String addDropdown(String label, Map<String, String> options, String value) {
        return addWidget("dropdown " + label, label, () -> new Dropdown(0, ROW_HEIGHT, label)).update(options, value);
    }

    protected String addKeybind(String label, String key) {
        return addWidget("keybind " + label, label, () -> new KeybindButton(0, ROW_HEIGHT, label)).update(key);
    }

    @SuppressWarnings("unchecked")
    private <T extends AbstractWidget> T addWidget(String name, String label, Supplier<T> factory) {
        if (!grouping) {
            rows.add(new Row(label));
        }

        String id = rows.size() + " " + name;
        T widget = (T) previousWidgets.get(id);
        if (widget == null) {
            widget = factory.get();
        }

        widgets.put(id, widget);
        rows.get(rows.size() - 1).widgets.add(widget);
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

    public void onClosed() {
    }

    public void render(PoseStack poseStack, int newScreenWidth, int newScreenHeight, int mouseX, int mouseY, float delta) {
        for (Map.Entry<String, FlatButton> tab : tabs.entrySet()) {
            if (tab.getValue().consumeClick()) {
                selectedTab = tab.getKey();
            }
        }

        previousTabs = tabs;
        tabs = new LinkedHashMap<>();
        previousWidgets = widgets;
        widgets = new LinkedHashMap<>();
        rows.clear();
        build();
        int headerHeight = tabs.isEmpty() ? TITLE_HEIGHT : TITLE_HEIGHT + ROW_HEIGHT;
        height = headerHeight + PADDING * 2 - ROW_GAP + rows.size() * (ROW_HEIGHT + ROW_GAP);

        if (screenWidth != newScreenWidth || screenHeight != newScreenHeight) {
            screenWidth = newScreenWidth;
            screenHeight = newScreenHeight;
            x = (screenWidth - width) / 2;
            y = (screenHeight - height) / 2;
        }

        x = Mth.clamp(x, 0, Math.max(0, screenWidth - width));
        y = Mth.clamp(y, 0, Math.max(0, screenHeight - height));
        closeButton.x = x + width - TITLE_HEIGHT;
        closeButton.y = y;

        Theme theme = Theme.getCurrent();
        fill(poseStack, x, y + TITLE_HEIGHT, x + width, y + height, theme.getBackground());
        fill(poseStack, x, y, x + width, y + TITLE_HEIGHT, theme.getTitle());
        font.draw(poseStack, title, x + PADDING, y + TEXT_OFFSET, theme.getText());
        closeButton.render(poseStack, mouseX, mouseY, delta);

        int tabIndex = 0;
        for (FlatButton tab : tabs.values()) {
            tab.x = x + width * tabIndex / tabs.size();
            tab.y = y + TITLE_HEIGHT;
            tabIndex++;
            tab.setWidth(x + width * tabIndex / tabs.size() - tab.x);
            tab.render(poseStack, mouseX, mouseY, delta);
        }

        Dropdown dropdown = getOpenDropdown();
        boolean covered = dropdown != null && dropdown.isOverList(mouseX, mouseY);
        int rowY = y + headerHeight + PADDING;
        for (Row row : rows) {
            int left = x + PADDING;
            if (row.label != null) {
                font.draw(poseStack, row.label, left, rowY + TEXT_OFFSET, theme.getText());
                left += row.widgets.size() > 1 ? LABEL_WIDTH : width / 2 - PADDING;
            }

            int columnWidth = (x + width - PADDING - left + ROW_GAP) / Math.max(1, row.widgets.size());
            for (AbstractWidget widget : row.widgets) {
                widget.x = left;
                widget.y = rowY;
                widget.setWidth(columnWidth - ROW_GAP);
                widget.render(poseStack, covered ? -1 : mouseX, covered ? -1 : mouseY, delta);
                left += columnWidth;
            }
            rowY += ROW_HEIGHT + ROW_GAP;
        }

        if (dropdown != null) {
            dropdown.renderList(poseStack, mouseX, mouseY);
        }

        if (closeButton.consumeClick()) {
            Overlay.close();
        }
    }

    @Override
    public List<? extends GuiEventListener> children() {
        List<AbstractWidget> children = new ArrayList<>(widgets.values());
        children.addAll(tabs.values());
        children.add(closeButton);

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
            if (widget instanceof Slider) {
                ((Slider) widget).setFocus(widget == listener);
            } else if (widget instanceof Dropdown && widget != listener) {
                ((Dropdown) widget).close();
            } else if (widget instanceof KeybindButton && widget != listener) {
                ((KeybindButton) widget).stopListening();
            }
        }
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        moving = false;
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }

        setFocused(null);
        if (!isMouseOver(mouseX, mouseY)) {
            return false;
        }

        moving = mouseY < y + TITLE_HEIGHT;
        grabX = mouseX - x;
        grabY = mouseY - y;
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        Dropdown dropdown = getOpenDropdown();
        return dropdown != null && dropdown.mouseScrolled(mouseX, mouseY, amount);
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

        private Row(String label) {
            this.label = label;
        }
    }
}
