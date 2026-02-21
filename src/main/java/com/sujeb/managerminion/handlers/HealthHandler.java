package com.sujeb.managerminion.handlers;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;

public class HealthHandler implements HttpHandler {
    private final String modVersion;
    private final Gson gson = new Gson();

    public HealthHandler(String modVersion) {
        this.modVersion = modVersion;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!HttpUtils.validateGet(exchange)) return;

        JsonObject root = new JsonObject();
        root.addProperty("status", "ok");
        root.addProperty("version", modVersion);

        HttpUtils.sendResponse(exchange, 200, gson.toJson(root));
    }
}
