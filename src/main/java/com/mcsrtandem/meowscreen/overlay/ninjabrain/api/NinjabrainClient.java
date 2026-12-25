package com.mcsrtandem.meowscreen.overlay.ninjabrain.api;

import com.mcsrtandem.meowscreen.util.EventStream;
import lombok.Getter;

@Getter
public class NinjabrainClient {
    private final EventStream<Stronghold> stronghold;
    private final EventStream<Boat> boat;
    private final EventStream<InformationMessages> messages;

    public NinjabrainClient(String url) {
        stronghold = new EventStream<>(url + "/api/v1/stronghold/events", Stronghold.class);
        boat = new EventStream<>(url + "/api/v1/boat/events", Boat.class);
        messages = new EventStream<>(url + "/api/v1/information-messages/events", InformationMessages.class);
    }
}
