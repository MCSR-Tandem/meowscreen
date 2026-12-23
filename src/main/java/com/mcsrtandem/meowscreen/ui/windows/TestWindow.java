package com.mcsrtandem.meowscreen.ui.windows;

import com.mcsrtandem.meowscreen.Config;
import com.mcsrtandem.meowscreen.Meowscreen;
import com.mcsrtandem.meowscreen.ui.Window;

public class TestWindow extends Window {
    private final Config config = Meowscreen.getConfig();

    public TestWindow() {
        super("Meowscreen", 260);
        addButton("test button");
    }

    @Override
    public void onClosed() {
        config.save();
    }

}
