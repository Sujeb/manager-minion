package com.megalomon.hytalestatusapi.handlers;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.hypixel.hytale.common.plugin.PluginManifest;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.plugin.PluginBase;
import com.hypixel.hytale.server.core.plugin.PluginManager;
import com.megalomon.hytalestatusapi.StatusApiConfig;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class PluginsHandler implements HttpHandler {
    private final StatusApiConfig config;
    private final Gson gson = new Gson();

    public PluginsHandler(StatusApiConfig config) {
        this.config = config;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // Strict Localhost Check
        // Enforce localhost regardless of config
        if (!HttpUtils.isLocalhost(exchange)) {
            HttpUtils.sendForbidden(exchange);
            return;
        }

        JsonArray pluginsArray = new JsonArray();

        for (PluginBase plugin : PluginManager.get().getPlugins()) {
            JsonObject pluginObj = new JsonObject();
            pluginObj.addProperty("name", plugin.getName());
            pluginObj.addProperty("version", plugin.getManifest().getVersion().toString()); // Explicit toString for
                                                                                            // Semver
            pluginObj.addProperty("identifier", plugin.getIdentifier().toString());
            pluginObj.addProperty("state", plugin.getState().name());
            // pluginObj.addProperty("description", plugin.getDescription()); // Might be
            // useful
            pluginsArray.add(pluginObj);
        }

        JsonObject root = new JsonObject();
        root.add("plugins", pluginsArray);

        String jsonResponse = gson.toJson(root);
        byte[] bytes = jsonResponse.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
