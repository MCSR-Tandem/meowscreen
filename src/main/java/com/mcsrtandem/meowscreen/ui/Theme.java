package com.mcsrtandem.meowscreen.ui;

import blue.endless.jankson.JsonObject;
import com.mcsrtandem.meowscreen.Meowscreen;
import com.mcsrtandem.meowscreen.preset.Preset;
import com.mcsrtandem.meowscreen.preset.PresetFolder;
import lombok.Getter;
import net.minecraft.util.Mth;

import java.util.Map;

@Getter
public class Theme extends Preset {
    public static final String DEFAULT = "frappe";
    private static final PresetFolder<Theme> THEMES = new PresetFolder<>("themes", DEFAULT, Theme::new);

    private final double opacity;
    private final int background;
    private final int title;
    private final int widget;
    private final int hovered;
    private final int text;
    private final int accent;
    private final int error;
    private final int comment;

    private Theme(String fileName, JsonObject json) {
        super(fileName, json);

        this.opacity = Mth.clamp(json.getDouble("opacity", 0.9), 0, 1);

        this.background = applyOpacity(parseColour(json, "background"));
        this.title = applyOpacity(parseColour(json, "title"));
        this.widget = parseColour(json, "widget");
        this.hovered = parseColour(json, "hovered");

        this.text = parseColour(json, "text");
        this.accent = parseColour(json, "accent");
        this.error = parseColour(json, "error");
        this.comment = json.containsKey("comment") ? parseColour(json, "comment") : mix(text, background);
    }

    public static Theme getCurrent() {
        return THEMES.get(Meowscreen.getConfig().getTheme());
    }

    public static Theme getDefault() {
        return THEMES.getDefault();
    }

    public static Map<String, String> getNames() {
        return THEMES.getNames();
    }

    public static void load() {
        THEMES.load();
    }

    private static int parseColour(JsonObject json, String key) {
        String colour = json.get(String.class, key);
        if (colour == null) {
            throw new IllegalArgumentException("Missing colour " + key);
        }

        return Integer.decode(colour) | 0xFF000000;
    }

    private static int mix(int first, int second) {
        return 0xFF000000 | ((first & 0xFEFEFE) + (second & 0xFEFEFE)) / 2;
    }

    private int applyOpacity(int colour) {
        return colour & 0xFFFFFF | (int) Math.round(opacity * 255) << 24;
    }
}
