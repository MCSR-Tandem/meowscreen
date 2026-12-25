package com.mcsrtandem.meowscreen.util;

import com.google.gson.Gson;
import lombok.Getter;
import lombok.extern.log4j.Log4j2;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URL;
import java.nio.charset.StandardCharsets;

@Log4j2
public class EventStream<T> {
    private static final Gson GSON = new Gson();
    private static final String PREFIX = "data:";
    private static final int TIMEOUT = 1000;

    private final String url;
    private final Class<T> type;
    @Getter
    private volatile T latest;
    @Getter
    private volatile boolean lost;

    public EventStream(String url, Class<T> type) {
        this.url = url;
        this.type = type;

        Thread thread = new Thread(this::run, "Meowscreen " + url);
        thread.setDaemon(true);
        thread.start();
    }

    private void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                read();
            } catch (IOException e) {
                log.debug("Lost {}", url, e);
            } catch (RuntimeException e) {
                log.warn("Couldn't read {}", url, e);
            }

            latest = null;
            lost = true;
            try {
                Thread.sleep(TIMEOUT);
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    private void read() throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection(Proxy.NO_PROXY);
        connection.setConnectTimeout(TIMEOUT);

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
            lost = false;
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith(PREFIX)) {
                    latest = GSON.fromJson(line.substring(PREFIX.length()), type);
                }
            }
        } finally {
            connection.disconnect();
        }
    }
}
