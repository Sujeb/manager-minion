package com.sujeb.managerminion.handlers;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.hypixel.hytale.server.core.plugin.PluginBase;
import com.hypixel.hytale.server.core.plugin.PluginManager;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;

public class PluginsHandler implements HttpHandler {
    private final Gson gson = new Gson();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!HttpUtils.validateGet(exchange)) return;

        JsonArray pluginsArray = new JsonArray();

        for (PluginBase plugin : PluginManager.get().getPlugins()) {
            JsonObject pluginObj = new JsonObject();
            pluginObj.addProperty("name", plugin.getName());
            pluginObj.addProperty("version", plugin.getManifest().getVersion().toString());
            pluginObj.addProperty("identifier", plugin.getIdentifier().toString());
            pluginObj.addProperty("state", plugin.getState().name());
            pluginObj.addProperty("enabled", plugin.isEnabled());
            pluginsArray.add(pluginObj);
        }

        JsonObject root = new JsonObject();
        root.add("plugins", pluginsArray);

        HttpUtils.sendResponse(exchange, 200, gson.toJson(root));
    }
}
