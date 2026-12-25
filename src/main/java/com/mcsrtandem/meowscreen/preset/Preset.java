package com.mcsrtandem.meowscreen.preset;

import blue.endless.jankson.JsonObject;
import lombok.Getter;

@Getter
public abstract class Preset {
    private final String fileName;
    private final String name;

    protected Preset(String fileName, JsonObject json) {
        this.fileName = fileName;

        String name = json.get(String.class, "name");
        this.name = name == null ? fileName : name;
    }
}
