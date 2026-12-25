package com.mcsrtandem.meowscreen.ui.windows;

import com.mcsrtandem.meowscreen.Meowscreen;
import com.mcsrtandem.meowscreen.config.Config;
import com.mcsrtandem.meowscreen.config.ConfigFile;
import com.mcsrtandem.meowscreen.config.ConfigHistory;
import com.mcsrtandem.meowscreen.mixin.WindowAccessor;
import com.mcsrtandem.meowscreen.mode.Mode;
import com.mcsrtandem.meowscreen.overlay.Overlay;
import com.mcsrtandem.meowscreen.overlay.image.ImageOverlay;
import com.mcsrtandem.meowscreen.ui.Theme;
import com.mcsrtandem.meowscreen.ui.Window;
import com.mcsrtandem.meowscreen.ui.WindowManager;
import com.mcsrtandem.meowscreen.ui.widgets.menu.MenuAction;
import net.minecraft.client.Minecraft;

import java.util.Arrays;
import java.util.List;

public class TestWindow extends Window {
    private static final String MODES = "Modes";
    private static final String GENERAL = "General";

    private static final ConfigHistory HISTORY = new ConfigHistory(Meowscreen.getConfig());

    private final Config config = Meowscreen.getConfig();
    private String page = MODES;
    private Overlay overlay;

    public TestWindow() {
        super("Meowscreen", 380);
    }

    @Override
    protected void build() {
        if (!WindowManager.isMouseHeld() && !isEditing()) {
            HISTORY.update();
        }

        buildEntries();

        if (overlay != null) {
            buildOverlay();
        } else if (page.equals(MODES)) {
            buildModes();
        } else {
            buildGeneral();
        }
    }


    private void buildEntries() {
        for (String name : Arrays.asList(MODES, GENERAL)) {
            if (addEntry(name, overlay == null && page.equals(name))) {
                page = name;
                overlay = null;
            }
        }

        addEntryHeading("Mirrors");
        buildEntries(config.getMirrors());

        List<Overlay> overlays = config.getOverlays();
        overlays.removeAll(config.getMirrors());
        addEntryHeading("Overlays");
        buildEntries(overlays);

        if (addEntry("+ Image", false)) {
            addImage();
        }
    }

    private void buildEntries(List<Overlay> overlays) {
        for (Overlay candidate : overlays) {
            if (!addEntry(candidate.getName(), candidate == overlay, getOverlayActions(candidate))) continue;

            overlay = candidate;
        }
    }


    private void buildGeneral() {
        config.setTheme(addDropdown("Theme", Theme.getNames(), Theme.getCurrent().getFileName()));
        config.setSensitivity(addSlider("Sensitivity", 0.01, 20, config.getSensitivity()));
        if (addToggle("Borderless", config.isBorderless()) != config.isBorderless()) toggleBorderless();
    }

    private void toggleBorderless() {
        config.setBorderless(!config.isBorderless());
        Minecraft minecraft = Minecraft.getInstance();

        if (config.isBorderless() == minecraft.getWindow().isFullscreen()) {
            ((WindowAccessor) (Object) minecraft.getWindow()).setActuallyFullscreen(false);
        } else {
            minecraft.getWindow().toggleFullScreen();
            minecraft.options.fullscreen = minecraft.getWindow().isFullscreen();
        }
    }

    private void buildModes() {
        startRow("");
        addLabel("Key");
        addLabel("Sensitivity");

        for (Mode mode : config.getModes()) {
            startRow(mode.getName());
            mode.setKey(addKeybind("Key", mode.getKey()));

            double current = mode.getSensitivity() == null ? config.getSensitivity() : mode.getSensitivity();
            double changed = addSlider("Sensitivity", 0.01, 20, current);
            if (changed != current) {
                mode.setSensitivity(changed == config.getSensitivity() ? null : changed);
            }
        }

        endRow();
    }

    private void buildOverlay() {
        Overlay shown = overlay;

        if (config.isRemovable(shown)) {
            startRow("Name");
            shown.setName(addTextBox("Name", shown.getName()));
            if (addButton("Remove")) {
                endRow();
                remove(shown);
                return;
            }
        }

        startRow("Show in");
        shown.setShownIn(Mode.NORMAL, addOption(Mode.NORMAL, shown.isShownIn(Mode.NORMAL)));
        for (Mode mode : config.getModes()) {
            shown.setShownIn(mode.getName(), addOption(mode.getName(), shown.isShownIn(mode.getName())));
        }

        endRow();
        if (shown.isToggleable()) {
            shown.setKey(addKeybind("Toggle key", shown.getKey()));
        }

        shown.buildPosition(this);
        shown.buildSettings(this);
    }


    @Override
    public List<MenuAction> getOverlayActions(Overlay target) {
        return Arrays.asList(
                new MenuAction("Duplicate", config.isRemovable(target), () -> overlay = config.duplicate(target)),
                new MenuAction("Remove", config.isRemovable(target), () -> remove(target)),
                new MenuAction("Center", true, target.getPosition()::center),
                new MenuAction("Reset position", true, target::resetPosition)
        );
    }

    private void remove(Overlay target) {
        config.remove(target);
        if (overlay == target) {
            overlay = null;
        }
    }

    private void addImage() {
        ImageOverlay image = new ImageOverlay();
        image.setShownIn(Mode.NORMAL, true);
        config.getModes().forEach(mode -> image.setShownIn(mode.getName(), true));
        config.getImages().add(image);
        overlay = image;
    }


    @Override
    protected void undo() {
        restore(HISTORY::undo);
    }

    @Override
    protected void redo() {
        restore(HISTORY::redo);
    }

    private void restore(Runnable change) {
        boolean borderless = config.isBorderless();
        change.run();
        if (config.isBorderless() != borderless) {
            config.setBorderless(borderless);
            toggleBorderless();
        }

        if (!config.getOverlays().contains(overlay)) {
            overlay = null;
        }
    }


    @Override
    public void onClosed() {
        ConfigFile.save(config);
    }

}
