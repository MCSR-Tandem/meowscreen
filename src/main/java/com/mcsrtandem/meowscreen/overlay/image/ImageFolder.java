package com.mcsrtandem.meowscreen.overlay.image;

import lombok.extern.log4j.Log4j2;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.Util;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;

@Log4j2
public class ImageFolder {
    private static final Path FOLDER = FabricLoader.getInstance().getConfigDir().resolve("meowscreen").resolve("images");

    public static Path getFile(String name) {
        return FOLDER.resolve(name);
    }

    public static Map<String, String> getNames() {
        Map<String, String> names = new TreeMap<>();
        if (!Files.isDirectory(FOLDER)) {
            return names;
        }

        try (DirectoryStream<Path> files = Files.newDirectoryStream(FOLDER, "*.{png,jpg,jpeg,bmp,PNG,JPG,JPEG,BMP}")) {
            for (Path file : files) {
                names.put(file.getFileName().toString(), file.getFileName().toString());
            }
        } catch (IOException e) {
            log.error("Couldn't list {}", FOLDER, e);
        }

        return names;
    }

    public static void open() {
        try {
            Files.createDirectories(FOLDER);
            Util.getPlatform().openFile(FOLDER.toFile());
        } catch (IOException e) {
            log.error("Couldn't open {}", FOLDER, e);
        }
    }
}
