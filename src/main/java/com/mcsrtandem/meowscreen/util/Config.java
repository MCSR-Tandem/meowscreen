package com.mcsrtandem.meowscreen.util;

import blue.endless.jankson.Jankson;
import blue.endless.jankson.JsonArray;
import blue.endless.jankson.JsonGrammar;
import blue.endless.jankson.JsonObject;
import blue.endless.jankson.api.SyntaxError;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mcsrtandem.meowscreen.mode.Mode;
import com.mcsrtandem.meowscreen.ui.Theme;
import com.mojang.blaze3d.platform.InputConstants;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.log4j.Log4j2;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;

@Log4j2
@Getter
public class Config {
    private static final Jankson JANKSON = Jankson.builder().build();
    private static final Gson GSON = new GsonBuilder().serializeNulls().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("meowscreen.json5");

    @Setter
    private String theme = Theme.getDefault().getFileName();

    @Setter
    private double sensitivity = 1;

    @Setter
    private boolean borderless;

    private final List<Mode> modes = Arrays.asList(
            new Mode("Thin", 384, 1, false),
            new Mode("Wide", 1, 0.25, false),
            new Mode("Eyezoom", 384, 16384, true),
            new Mode("Preemptive", 384, 16384, false)
    );

    public static Config load() {
        if (!Files.exists(FILE)) {
            return new Config();
        }

        try {
            Config config = parse(readFile());
            config.modes.forEach(mode -> InputConstants.getKey(mode.getKey()));
            if (config.theme != null) {
                return config;
            }

            log.error("{} has an unknown theme", FILE);
        } catch (IOException | SyntaxError | RuntimeException e) {
            log.error("Couldn't read {}", FILE, e);
        }

        backup();
        return new Config();
    }

    private static void copyComments(JsonObject from, JsonObject to) {
        for (String key : from.keySet()) {
            if (to.containsKey(key)) {
                to.setComment(key, from.getComment(key));
            }
        }

        JsonArray oldModes = from.get(JsonArray.class, "modes");
        JsonArray newModes = to.get(JsonArray.class, "modes");
        if (oldModes == null || newModes == null) {
            return;
        }

        for (int i = 0; i < newModes.size(); i++) {
            JsonObject newMode = (JsonObject) newModes.get(i);
            for (int j = 0; j < oldModes.size(); j++) {
                JsonObject oldMode = (JsonObject) oldModes.get(j);
                String oldName = oldMode.get(String.class, "name");
                String newName = newMode.get(String.class, "name");
                if (oldName == null || newName == null) {
                    log.warn("Mode old={} or new={} has no name", oldMode, newMode);
                    continue;
                }

                if (oldModes.size() == newModes.size() ? i == j : oldName.equals(newName)) {
                    newModes.setComment(i, oldModes.getComment(j));
                    copyComments(oldMode, newMode);
                    break;
                }
            }
        }
    }

    private static Config parse(String text) throws SyntaxError {
        return GSON.fromJson(JANKSON.load(text).toJson(), Config.class);
    }

    private static String readFile() throws IOException {
        return new String(Files.readAllBytes(FILE), StandardCharsets.UTF_8);
    }

    private static void backup() {
        try {
            Files.copy(FILE, FILE.resolveSibling("meowscreen.json5.broken"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            log.error("Couldn't back up {}", FILE, e);
        }
    }

    public void save() {
        try {
            String json = GSON.toJson(this);
            String text = JANKSON.load(json).toJson(JsonGrammar.JSON5);
            if (Files.exists(FILE)) {
                try {
                    String old = readFile();
                    if (GSON.toJson(parse(old)).equals(json)) {
                        return;
                    }

                    JsonObject target = JANKSON.load(json);
                    copyComments(JANKSON.load(old), target);
                    String commented = target.toJson(JsonGrammar.JSON5);
                    if (GSON.toJson(parse(commented)).equals(json)) {
                        text = commented;
                    }
                } catch (SyntaxError | RuntimeException e) {
                    log.warn("Couldn't keep the comments in {}", FILE, e);
                }
            }

            Files.createDirectories(FILE.getParent());
            Files.write(FILE, text.getBytes(StandardCharsets.UTF_8));
        } catch (IOException | SyntaxError e) {
            log.error("Couldn't save {}", FILE, e);
        }
    }
}
