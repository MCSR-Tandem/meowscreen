package com.mcsrtandem.meowscreen.config;

import blue.endless.jankson.*;
import blue.endless.jankson.api.SyntaxError;
import lombok.extern.log4j.Log4j2;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Log4j2
public class ConfigFile {
    private static final Jankson JANKSON = Jankson.builder().build();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("meowscreen.json5");

    public static Config load() {
        if (!Files.exists(FILE)) {
            return new Config();
        }

        try {
            Config config = parse(readFile());
            if (config.isValid()) {
                return config;
            }

            log.error("{} has an unknown theme or overlay setting", FILE);
        } catch (IOException | SyntaxError | RuntimeException e) {
            log.error("Couldn't read {}", FILE, e);
        }

        backup();
        return new Config();
    }

    public static void save(Config config) {
        try {
            String json = Config.GSON.toJson(config);
            String text = JANKSON.load(json).toJson(JsonGrammar.JSON5);

            if (Files.exists(FILE)) {
                try {
                    String old = readFile();
                    if (Config.GSON.toJson(parse(old)).equals(json)) {
                        return;
                    }

                    JsonObject target = JANKSON.load(json);
                    copyComments(JANKSON.load(old), target);
                    String commented = target.toJson(JsonGrammar.JSON5);

                    if (Config.GSON.toJson(parse(commented)).equals(json)) {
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


    private static void copyComments(JsonElement from, JsonElement to) {
        if (from instanceof JsonObject && to instanceof JsonObject) {
            JsonObject target = (JsonObject) to;
            ((JsonObject) from).forEach((key, value) -> {
                if (target.containsKey(key)) {
                    target.setComment(key, ((JsonObject) from).getComment(key));
                    copyComments(value, target.get(key));
                }
            });
        } else if (from instanceof JsonArray && to instanceof JsonArray) {
            for (int i = 0; i < Math.min(((JsonArray) from).size(), ((JsonArray) to).size()); i++) {
                ((JsonArray) to).setComment(i, ((JsonArray) from).getComment(i));
                copyComments(((JsonArray) from).get(i), ((JsonArray) to).get(i));
            }
        }
    }


    private static Config parse(String text) throws SyntaxError {
        return Config.GSON.fromJson(JANKSON.load(text).toJson(), Config.class);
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
}
