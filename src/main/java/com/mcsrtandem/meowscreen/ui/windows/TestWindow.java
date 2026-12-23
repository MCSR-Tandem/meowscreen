package com.mcsrtandem.meowscreen.ui.windows;

import com.mcsrtandem.meowscreen.Meowscreen;
import com.mcsrtandem.meowscreen.mixin.WindowAccessor;
import com.mcsrtandem.meowscreen.mode.Mode;
import com.mcsrtandem.meowscreen.ui.Theme;
import com.mcsrtandem.meowscreen.ui.Window;
import com.mcsrtandem.meowscreen.util.Config;
import net.minecraft.client.Minecraft;

public class TestWindow extends Window {
    private final Config config = Meowscreen.getConfig();

    public TestWindow() {
        super("Meowscreen", 280);
    }

    @Override
    protected void build() {
        if (addTab("Modes")) {
            buildModes();
        }

        if (addTab("General")) {
            config.setTheme(addDropdown("Theme", Theme.getNames(), Theme.getCurrent().getFileName()));
            config.setSensitivity(addSlider("Sensitivity", 0.01, 20, config.getSensitivity()));

            startRow("Borderless fullscreen");
            if (addButton(config.isBorderless() ? "On" : "Off")) toggleBorderless();
            endRow();
        }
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
        addLabel("Mirror");

        for (Mode mode : config.getModes()) {
            startRow(mode.getName());
            mode.setKey(addKeybind("Key", mode.getKey()));

            double current = mode.getSensitivity() == null ? config.getSensitivity() : mode.getSensitivity();
            double changed = addSlider("Sensitivity", 0.01, 20, current);
            if (changed != current) {
                mode.setSensitivity(changed == config.getSensitivity() ? null : changed);
            }

            if (addButton(mode.isMirror() ? "On" : "Off")) mode.setMirror(!mode.isMirror());
        }
        endRow();
    }

    @Override
    public void onClosed() {
        config.save();
    }

}
