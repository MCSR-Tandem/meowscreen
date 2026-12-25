package com.mcsrtandem.meowscreen.input;

import lombok.Setter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.gui.screens.inventory.SignEditScreen;

public class TextInputTracker {
    @Setter
    private static boolean textBoxFocused;

    public static boolean isTyping() {
        Screen screen = Minecraft.getInstance().screen;
        return textBoxFocused || screen instanceof BookEditScreen || screen instanceof SignEditScreen;
    }
}
