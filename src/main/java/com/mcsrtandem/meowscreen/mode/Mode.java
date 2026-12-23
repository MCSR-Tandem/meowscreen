package com.mcsrtandem.meowscreen.mode;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@NoArgsConstructor
public class Mode {
    private String name;
    private double width;
    private double height;

    @Setter
    private boolean mirror;

    @Setter
    private String key = "key.keyboard.unknown";

    @Setter
    private Double sensitivity;

    public Mode(String name, double width, double height, boolean mirror) {
        this.name = name;
        this.width = width;
        this.height = height;
        this.mirror = mirror;
    }
}
