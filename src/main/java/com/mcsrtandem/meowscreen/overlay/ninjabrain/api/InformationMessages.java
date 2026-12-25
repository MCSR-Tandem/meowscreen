package com.mcsrtandem.meowscreen.overlay.ninjabrain.api;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class InformationMessages {
    private final List<InformationMessage> informationMessages = new ArrayList<>();

    @Getter
    public static class InformationMessage {
        private String message = "";
    }
}
