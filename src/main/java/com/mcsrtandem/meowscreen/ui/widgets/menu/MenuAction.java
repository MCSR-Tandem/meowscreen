package com.mcsrtandem.meowscreen.ui.widgets.menu;

import lombok.Value;

@Value
public class MenuAction {
    String text;
    boolean enabled;
    Runnable task;
}
