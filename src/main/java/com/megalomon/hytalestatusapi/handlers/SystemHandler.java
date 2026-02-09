package com.megalomon.hytalestatusapi.handlers;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.megalomon.hytalestatusapi.StatusApiConfig;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class SystemHandler implements HttpHandler {
    private final StatusApiConfig config;
    private final Gson gson = new Gson();

    public SystemHandler(StatusApiConfig config) {
        this.config = config;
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
        
        // Memory
        Runtime runtime = Runtime.getRuntime();
        long maxMemory = runtime.maxMemory();
        long totalMemory = runtime.totalMemory();
        long freeMemory = runtime.freeMemory();
        long usedMemory = totalMemory - freeMemory;
        
        JsonObject memory = new JsonObject();
        memory.addProperty("max", maxMemory);
        memory.addProperty("total", totalMemory);
        memory.addProperty("free", freeMemory);
        memory.addProperty("used", usedMemory);
        root.add("memory", memory);

        // OS & Java
        JsonObject osInfo = new JsonObject();
        osInfo.addProperty("name", System.getProperty("os.name"));
        osInfo.addProperty("arch", System.getProperty("os.arch"));
        osInfo.addProperty("version", System.getProperty("os.version"));
        osInfo.addProperty("cores", runtime.availableProcessors());
        root.add("os", osInfo);

        JsonObject javaInfo = new JsonObject();
        javaInfo.addProperty("version", System.getProperty("java.version"));
        javaInfo.addProperty("vendor", System.getProperty("java.vendor"));
        root.add("java", javaInfo);

        String jsonResponse = gson.toJson(root);
        byte[] bytes = jsonResponse.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
