package com.mcsrtandem.meowscreen.ui;

import blue.endless.jankson.Jankson;
import blue.endless.jankson.JsonObject;
import blue.endless.jankson.api.SyntaxError;
import com.mcsrtandem.meowscreen.Meowscreen;
import lombok.Getter;
import lombok.extern.log4j.Log4j2;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Mth;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;

@Log4j2
@Getter
public class Theme {
    public static final String DEFAULT = "frappe";
    private static final String EXTENSION = ".json5";
    private static final Path FOLDER = FabricLoader.getInstance().getConfigDir().resolve("meowscreen").resolve("themes");
    private static final List<Theme> THEMES = new ArrayList<>();


    private final String fileName;
    private final String name;
    private final double opacity;
    private final int background;
    private final int title;
    private final int widget;
    private final int hovered;
    private final int text;
    private final int accent;
    private final int error;

    private Theme(String fileName, JsonObject json) {
        this.fileName = fileName;

        String name = json.get(String.class, "name");
        this.name = name == null ? fileName : name;

        this.opacity = Mth.clamp(json.getDouble("opacity", 0.9), 0, 1);
        this.background = applyOpacity(parseColor(json, "background"));
        this.title = applyOpacity(parseColor(json, "title"));
        this.widget = parseColor(json, "widget");
        this.hovered = parseColor(json, "hovered");
        this.text = parseColor(json, "text");
        this.accent = parseColor(json, "accent");
        this.error = parseColor(json, "error");
    }

    public static Theme getCurrent() {
        Theme theme = Theme.getFromFileName(Meowscreen.getConfig().getTheme());
        return theme == null ? getDefault() : theme;
    }

    public static Theme getFromFileName(String fileName) {
        for (Theme theme : THEMES) {
            if (theme.getFileName().equals(fileName)) {
                return theme;
            }
        }

        return null;
    }

    public static Theme getDefault() {
        return Theme.getFromFileName(DEFAULT);
    }

    public static Map<String, String> getNames() {
        Map<String, String> names = new LinkedHashMap<>();
        for (Theme theme : THEMES) {
            names.put(theme.getFileName(), theme.getName());
        }

        return names;
    }

    public static void load() {
        THEMES.clear();

        try {
            loadDefaultThemes();

            try (DirectoryStream<Path> files = Files.newDirectoryStream(FOLDER, "*" + EXTENSION)) {
                for (Path file : files) {
                    loadFile(file);
                }
            }
        } catch (IOException e) {
            log.error("Couldn't load themes from {}", FOLDER, e);
        }

        THEMES.sort(Comparator.comparing(Theme::getName));
    }

    private static void loadFile(Path file) {
        try (InputStream stream = Files.newInputStream(file)) {
            String fileName = file.getFileName().toString().replace(EXTENSION, "");
            if (getFromFileName(fileName) == null) {
                THEMES.add(read(fileName, stream));
            }
        } catch (IOException | SyntaxError | RuntimeException e) {
            log.error("Couldn't read theme {}", file, e);
        }
    }

    private static void loadDefaultThemes() throws IOException {
        // get all themes from jar
        Path themes = FabricLoader.getInstance().getModContainer("meowscreen").get()
                .findPath("assets/meowscreen/themes").get();

        try (DirectoryStream<Path> files = Files.newDirectoryStream(themes)) {
            for (Path file : files) {
                loadFile(file);
                try {
                    Files.createDirectories(FOLDER);
                    Files.copy(file, FOLDER.resolve(file.getFileName().toString()), StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException e) {
                    log.error("Couldn't copy theme {}", file, e);
                }
            }
        }
    }

    private static Theme read(String fileName, InputStream stream) throws IOException, SyntaxError {
        return new Theme(fileName, Jankson.builder().build().load(stream));
    }

    private static int parseColor(JsonObject json, String key) {
        String color = json.get(String.class, key);
        if (color == null) {
            throw new IllegalArgumentException("Missing color " + key);
        }

        return Integer.decode(color) | 0xFF000000;
    }

    private int applyOpacity(int color) {
        return color & 0xFFFFFF | (int) Math.round(opacity * 255) << 24;
    }
}
