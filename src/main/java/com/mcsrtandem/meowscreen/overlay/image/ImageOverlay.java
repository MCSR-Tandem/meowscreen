package com.mcsrtandem.meowscreen.overlay.image;

import com.mcsrtandem.meowscreen.overlay.TextureOverlay;
import com.mcsrtandem.meowscreen.ui.Window;
import com.mojang.blaze3d.platform.NativeImage;
import lombok.extern.log4j.Log4j2;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.Map;

@Log4j2
public class ImageOverlay extends TextureOverlay {
    private String file = "";

    public ImageOverlay() {
        super("Image");
    }

    private static void premultiply(NativeImage image) {
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int colour = image.getPixelRGBA(x, y);
                int alpha = colour >>> 24;

                int first = (colour & 0xFF) * alpha / 255;
                int second = (colour >> 8 & 0xFF) * alpha / 255;
                int third = (colour >> 16 & 0xFF) * alpha / 255;

                image.setPixelRGBA(x, y, alpha << 24 | third << 16 | second << 8 | first);
            }
        }
    }

    @Override
    public void buildSettings(Window window) {
        super.buildSettings(window);
        Map<String, String> files = ImageFolder.getNames();
        files.put("", "None");
        files.putIfAbsent(file, file);
        window.startRow("File");
        file = window.addDropdown("File", files, file);

        if (window.addButton("Open folder")) {
            ImageFolder.open();
        }

        window.endRow();

        if (getTexture() == null && !file.isEmpty()) {
            window.addError("Couldn't read " + file);
        }

        buildPreview(window);
    }

    @Override
    public boolean isValid() {
        return super.isValid() && file != null;
    }

    @Override
    protected Object getSource() {
        return file;
    }

    @Override
    protected NativeImage loadImage() {
        if (file.isEmpty()) {
            return null;
        }

        try (InputStream stream = Files.newInputStream(ImageFolder.getFile(file))) {
            NativeImage image = NativeImage.read(stream);
            premultiply(image);
            return image;
        } catch (IOException | RuntimeException e) {
            log.error("Couldn't read image {}", file, e);
            return null;
        }
    }
}
