package com.mcsrtandem.meowscreen.overlay;

import com.mcsrtandem.meowscreen.overlay.layout.Position;
import com.mcsrtandem.meowscreen.overlay.layout.Rect;
import com.mcsrtandem.meowscreen.overlay.layout.Region;
import com.mcsrtandem.meowscreen.ui.Window;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import lombok.Getter;
import net.minecraft.client.renderer.texture.DynamicTexture;

public abstract class TextureOverlay extends Overlay {
    @Getter
    private final Position position = getDefaultPosition();
    private double scale = 1;
    private double opacity = 1;

    private transient DynamicTexture texture;
    private transient Object loadedSource;

    protected TextureOverlay(String name) {
        super(name);
    }

    protected abstract Object getSource();

    protected abstract NativeImage loadImage();

    @Override
    protected Position getDefaultPosition() {
        return new Position(Region.SCREEN, 0.5, 0.5, 0, 0);
    }


    @Override
    public void buildSettings(Window window) {
        scale = window.addSlider("Size", 0.1, 5, scale);
        buildOpacity(window);
    }

    protected void buildOpacity(Window window) {
        opacity = Math.min(1, window.addSlider("Opacity", 0.01, 1, opacity));
    }

    protected void buildPreview(Window window) {
        if (getTexture() != null) {
            window.addPreview("Preview", getRect(), this::draw);
        }
    }

    @Override
    public boolean isValid() {
        return super.isValid() && scale > 0 && opacity >= 0 && opacity <= 1;
    }

    @Override
    public void close() {
        if (texture != null) {
            texture.close();
        }

        texture = null;
        loadedSource = null;
    }


    protected DynamicTexture getTexture() {
        if (!getSource().equals(loadedSource)) {
            close();
            loadedSource = getSource();
            NativeImage image = loadImage();

            texture = image == null ? null : new DynamicTexture(image);
        }

        return texture;
    }

    private Rect getRect() {
        NativeImage image = texture.getPixels();
        return position.place(image.getWidth() * scale, image.getHeight() * scale).round();
    }

    @Override
    protected Rect draw(RenderTarget game) {
        if (getTexture() == null || getRect().isEmpty()) {
            return null;
        }

        float shade = (float) opacity;
        texture.bind();
        texture.setFilter(true, false);

        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        RenderSystem.color4f(shade, shade, shade, shade);

        getRect().drawTexture(0, 0, 1, 1);

        RenderSystem.color4f(1, 1, 1, 1);
        RenderSystem.defaultBlendFunc();

        return getRect();
    }
}
