package com.mcsrtandem.meowscreen;

import com.mcsrtandem.meowscreen.ui.Theme;
import com.mcsrtandem.meowscreen.util.Config;
import lombok.Getter;
import net.fabricmc.api.ClientModInitializer;

public class Meowscreen implements ClientModInitializer {
    @Getter
    private static Config config;

    @Override
    public void onInitializeClient() {
        Theme.load();
        config = Config.load();
    }
}
