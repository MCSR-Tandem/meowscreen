package com.mcsrtandem.meowscreen.preset;

import blue.endless.jankson.Jankson;
import blue.endless.jankson.JsonObject;
import blue.endless.jankson.api.SyntaxError;
import lombok.extern.log4j.Log4j2;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.function.BiFunction;

@Log4j2
public class PresetFolder<T extends Preset> {
    private static final String EXTENSION = ".json5";

    private final String name;
    private final String defaultFileName;
    private final BiFunction<String, JsonObject, T> reader;
    private final Path folder;
    private final List<T> presets = new ArrayList<>();

    public PresetFolder(String name, String defaultFileName, BiFunction<String, JsonObject, T> reader) {
        this.name = name;
        this.defaultFileName = defaultFileName;
        this.reader = reader;
        this.folder = FabricLoader.getInstance().getConfigDir().resolve("meowscreen").resolve(name);
    }

    public T get(String fileName) {
        T preset = find(fileName);
        return preset == null ? getDefault() : preset;
    }

    public T getDefault() {
        return find(defaultFileName);
    }

    public Map<String, String> getNames() {
        Map<String, String> names = new LinkedHashMap<>();
        for (T preset : presets) {
            names.put(preset.getFileName(), preset.getName());
        }

        return names;
    }


    public void load() {
        presets.clear();

        try {
            loadDefaults();

            try (DirectoryStream<Path> files = Files.newDirectoryStream(folder, "*" + EXTENSION)) {
                for (Path file : files) {
                    loadFile(file);
                }
            }
        } catch (IOException e) {
            log.error("Couldn't load {} from {}", name, folder, e);
        }

        presets.sort(Comparator.comparing(Preset::getName));
    }


    private T find(String fileName) {
        for (T preset : presets) {
            if (preset.getFileName().equals(fileName)) {
                return preset;
            }
        }

        return null;
    }

    private void loadFile(Path file) {
        try (InputStream stream = Files.newInputStream(file)) {
            String fileName = file.getFileName().toString().replace(EXTENSION, "");
            if (find(fileName) == null) {
                presets.add(reader.apply(fileName, Jankson.builder().build().load(stream)));
            }
        } catch (IOException | SyntaxError | RuntimeException e) {
            log.error("Couldn't read {}", file, e);
        }
    }

    private void loadDefaults() throws IOException {
        Path defaults = FabricLoader.getInstance().getModContainer("meowscreen").get()
                .findPath("assets/meowscreen/" + name).get();

        try (DirectoryStream<Path> files = Files.newDirectoryStream(defaults)) {
            for (Path file : files) {
                loadFile(file);
                try {
                    Files.createDirectories(folder);
                    Files.copy(file, folder.resolve(file.getFileName().toString()), StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException e) {
                    log.error("Couldn't copy {}", file, e);
                }
            }
        }
    }
}
