package com.megalomon.hytalestatusapi.handlers;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.megalomon.hytalestatusapi.StatusApiConfig;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class WorldsHandler implements HttpHandler {
    private final StatusApiConfig config;
    private final Gson gson = new Gson();

    public WorldsHandler(StatusApiConfig config) {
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

        JsonArray worldsArray = new JsonArray();
        Universe universe = Universe.get();

        if (universe != null) {
            for (World world : universe.getWorlds().values()) {
                JsonObject worldObj = new JsonObject();
                worldObj.addProperty("name", world.getName());
                worldObj.addProperty("players", world.getPlayerCount());
                worldObj.addProperty("tps", world.getTps());
                worldObj.addProperty("gameTime", world.getWorldConfig().getGameTime().toString());
                worldObj.addProperty("isTicking", world.isTicking());
                worldObj.addProperty("isPaused", world.isPaused());
                worldsArray.add(worldObj);
            }
        }

        JsonObject root = new JsonObject();
        root.add("worlds", worldsArray);

        String jsonResponse = gson.toJson(root);
        byte[] bytes = jsonResponse.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
