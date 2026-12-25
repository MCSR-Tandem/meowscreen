package com.mcsrtandem.meowscreen;

import com.mcsrtandem.meowscreen.config.Config;
import com.mcsrtandem.meowscreen.config.ConfigFile;
import com.mcsrtandem.meowscreen.overlay.crosshair.CrosshairPreset;
import com.mcsrtandem.meowscreen.ui.Theme;
import lombok.Getter;
import net.fabricmc.api.ClientModInitializer;

public class Meowscreen implements ClientModInitializer {
    @Getter
    private static Config config;

    @Override
    public void onInitializeClient() {
        Theme.load();
        CrosshairPreset.load();
        config = ConfigFile.load();
    }
}
