package com.mcsrtandem.meowscreen.config;

import com.google.gson.GsonBuilder;
import com.google.gson.InstanceCreator;
import com.mcsrtandem.meowscreen.overlay.Overlay;
import com.mcsrtandem.meowscreen.util.History;
import lombok.Value;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

public class ConfigHistory {
    private final Config config;
    private final History<Snapshot> history = new History<>();
    private Snapshot current;

    public ConfigHistory(Config config) {
        this.config = config;
        current = takeSnapshot();
    }

    public void update() {
        Snapshot latest = takeSnapshot();
        if (!latest.getJson().equals(current.getJson())) {
            history.add(current);
            current = latest;
        }
    }

    public void undo() {
        update();
        restore(history.undo(current));
    }

    public void redo() {
        update();
        restore(history.redo(current));
    }

    private Snapshot takeSnapshot() {
        List<Object> parts = new ArrayList<>(config.getModes());
        parts.addAll(config.getOverlays());
        parts.add(config);

        return new Snapshot(Config.GSON.toJson(config), parts);
    }

    private void restore(Snapshot snapshot) {
        List<Overlay> before = config.getOverlays();
        GsonBuilder builder = new GsonBuilder();

        snapshot.getParts().stream().collect(Collectors.groupingBy(Object::getClass)).forEach((type, parts) -> {
            Iterator<Object> iterator = parts.iterator();
            builder.registerTypeAdapter(type, (InstanceCreator<Object>) ignored -> iterator.next());
        });
        builder.create().fromJson(snapshot.getJson(), Config.class);

        before.removeAll(config.getOverlays());
        before.forEach(Overlay::close);
        current = snapshot;
    }

    @Value
    private static class Snapshot {
        String json;
        List<Object> parts;
    }
}
