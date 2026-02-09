package com.megalomon.hytalestatusapi.handlers;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.hypixel.hytale.logger.backend.HytaleLoggerBackend;
import com.megalomon.hytalestatusapi.StatusApiConfig;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.LogRecord;

public class LogHandler implements HttpHandler {
    private final StatusApiConfig config;
    private final Gson gson = new Gson();
    private final LimitedQueue<LogRecord> logBuffer;

    public LogHandler(StatusApiConfig config) {
        this.config = config;
        this.logBuffer = new LimitedQueue<>(config.logLines);
        // Subscribe to Hytale's root logger
        HytaleLoggerBackend.subscribe(this.logBuffer);
    }

    public void shutdown() {
        HytaleLoggerBackend.unsubscribe(this.logBuffer);
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (config.localhostOnly) {
            String remoteAddr = exchange.getRemoteAddress().getAddress().getHostAddress();
            if (!remoteAddr.equals("127.0.0.1") && !remoteAddr.equals("0:0:0:0:0:0:0:1")) {
                String response = "403 Forbidden: Localhost access only enabled in config.";
                exchange.sendResponseHeaders(403, response.length());
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(response.getBytes(StandardCharsets.UTF_8));
                }
                return;
            }
        }

        JsonObject root = new JsonObject();
        JsonArray logsArray = new JsonArray();

        for (LogRecord record : logBuffer) {
            String msg = "[" + record.getLevel().getName() + "] " + record.getMessage();
            logsArray.add(msg);
        }

        root.add("logs", logsArray);

        String jsonResponse = gson.toJson(root);
        byte[] bytes = jsonResponse.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    // Custom CopyOnWriteArrayList to limit size
    public static class LimitedQueue<E> extends CopyOnWriteArrayList<E> {
        private final int limit;

        public LimitedQueue(int limit) {
            this.limit = limit;
        }

        @Override
        public boolean add(E e) {
            super.add(e);
            while (size() > limit) {
                remove(0);
            }
            return true;
        }
    }
}
