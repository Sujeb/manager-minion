package com.sujeb.managerminion.handlers;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.hypixel.hytale.common.plugin.PluginManifest;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.plugin.PluginBase;
import com.hypixel.hytale.server.core.plugin.PluginManager;
import com.sujeb.managerminion.MinionConfig;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;

public class PluginsHandler implements HttpHandler {
    private final MinionConfig config;
    private final Gson gson = new Gson();

    public PluginsHandler(MinionConfig config) {
        this.config = config;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        JsonArray pluginsArray = new JsonArray();

        for (PluginBase plugin : PluginManager.get().getPlugins()) {
            JsonObject pluginObj = new JsonObject();
            pluginObj.addProperty("name", plugin.getName());
            pluginObj.addProperty("version", plugin.getManifest().getVersion().toString()); // Explicit toString for
                                                                                            // Semver
            pluginObj.addProperty("identifier", plugin.getIdentifier().toString());
            pluginObj.addProperty("state", plugin.getState().name());
            pluginObj.addProperty("enabled", plugin.isEnabled());
            pluginsArray.add(pluginObj);
        }

        JsonObject root = new JsonObject();
        root.add("plugins", pluginsArray);

        String jsonResponse = gson.toJson(root);
        HttpUtils.sendResponse(exchange, 200, jsonResponse);
    }
}
