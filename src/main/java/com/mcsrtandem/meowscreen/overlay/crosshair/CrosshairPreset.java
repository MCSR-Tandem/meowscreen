package com.mcsrtandem.meowscreen.overlay.crosshair;

import blue.endless.jankson.JsonObject;
import com.mcsrtandem.meowscreen.preset.Preset;
import com.mcsrtandem.meowscreen.preset.PresetFolder;
import lombok.Getter;
import net.minecraft.util.Mth;

import java.util.Map;

@Getter
public class CrosshairPreset extends Preset {
    public static final String DEFAULT = "cross";
    private static final PresetFolder<CrosshairPreset> PRESETS = new PresetFolder<>("crosshairs", DEFAULT, CrosshairPreset::new);

    private final int length;
    private final int thickness;
    private final int gap;
    private final boolean dot;
    private final boolean outline;

    private CrosshairPreset(String fileName, JsonObject json) {
        super(fileName, json);
        this.length = parseSize(json, "length", 0, 100);
        this.thickness = parseSize(json, "thickness", 1, 20);
        this.gap = parseSize(json, "gap", 0, 50);
        this.dot = json.getBoolean("dot", false);
        this.outline = json.getBoolean("outline", false);
    }

    public static CrosshairPreset get(String fileName) {
        return PRESETS.get(fileName);
    }

    public static Map<String, String> getNames() {
        return PRESETS.getNames();
    }

    public static void load() {
        PRESETS.load();
    }

    private static int parseSize(JsonObject json, String key, int min, int max) {
        if (!json.containsKey(key)) {
            throw new IllegalArgumentException("Missing " + key);
        }

        return Mth.clamp(json.getInt(key, min), min, max);
    }
}
