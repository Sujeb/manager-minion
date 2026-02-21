package com.sujeb.managerminion.handlers;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;

public class StatusHandler implements HttpHandler {
    private final Gson gson = new Gson();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!HttpUtils.validateGet(exchange)) return;

        JsonObject root = new JsonObject();
        HytaleServer server = HytaleServer.get();
        Universe universe = Universe.get();

        root.addProperty("status", "RUNNING");
        if (server.isBooting()) {
            root.addProperty("status", "BOOTING");
        } else if (server.isShuttingDown()) {
            root.addProperty("status", "SHUTTING_DOWN");
        }

        root.addProperty("max_players", server.getConfig().getMaxPlayers());
        root.addProperty("boot_time", server.getBootStart());
        root.addProperty("uptime_seconds", (System.currentTimeMillis() - server.getBootStart()) / 1000);

        // Players
        int playerCount = 0;
        JsonArray playersArray = new JsonArray();

        if (universe != null) {
            playerCount = universe.getPlayerCount();
            for (PlayerRef player : universe.getPlayers()) {
                JsonObject playerObj = new JsonObject();
                playerObj.addProperty("name", player.getUsername());
                playerObj.addProperty("uuid", player.getUuid().toString());

                Transform transform = player.getTransform();
                if (transform != null) {
                    Vector3d pos = transform.getPosition();
                    playerObj.addProperty("x", pos.getX());
                    playerObj.addProperty("y", pos.getY());
                    playerObj.addProperty("z", pos.getZ());
                }
                playersArray.add(playerObj);
            }
        }
        root.addProperty("players", playerCount);
        root.add("player_list", playersArray);

        HttpUtils.sendResponse(exchange, 200, gson.toJson(root));
    }
}
