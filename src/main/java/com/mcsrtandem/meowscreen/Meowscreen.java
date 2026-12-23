package com.mcsrtandem.meowscreen;

import lombok.Getter;
import net.fabricmc.api.ClientModInitializer;

public class Meowscreen implements ClientModInitializer {
    @Getter
    private static Config config;

    @Override
    public void onInitializeClient() {
        config = Config.load();
    }
}
