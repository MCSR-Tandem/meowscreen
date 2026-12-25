package com.mcsrtandem.meowscreen.mode;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@NoArgsConstructor
public class Mode {
    public static final String NORMAL = "Normal";

    private String name;
    private double width;
    private double height;

    @Setter
    private String key = "key.keyboard.unknown";

    @Setter
    private Double sensitivity;

    public Mode(String name, double width, double height) {
        this.name = name;
        this.width = width;
        this.height = height;
    }
}
