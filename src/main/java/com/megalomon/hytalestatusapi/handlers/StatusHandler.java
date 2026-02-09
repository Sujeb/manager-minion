package com.megalomon.hytalestatusapi.handlers;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.megalomon.hytalestatusapi.StatusApiConfig;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class StatusHandler implements HttpHandler {
    private final StatusApiConfig config;
    private final Gson gson = new Gson();

    public StatusHandler(StatusApiConfig config) {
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
        HytaleServer server = HytaleServer.get();
        Universe universe = Universe.get();

        root.addProperty("status", "RUNNING"); // Could check server.isBooting() etc.
        if (server.isBooting()) {
             root.addProperty("status", "BOOTING");
        } else if (server.isShuttingDown()) {
             root.addProperty("status", "SHUTTING_DOWN");
        }

        root.addProperty("max_players", server.getConfig().getMaxPlayers());
        root.addProperty("boot_time", server.getBootStart());
        
        // Players
        int playerCount = 0;
        JsonArray playersArray = new JsonArray();
        
        if (universe != null) {
            playerCount = universe.getPlayerCount();
            for (PlayerRef player : universe.getPlayers()) {
                JsonObject playerObj = new JsonObject();
                playerObj.addProperty("name", player.getUsername());
                playerObj.addProperty("uuid", player.getUuid().toString());
                
                // Position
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

        String jsonResponse = gson.toJson(root);
        byte[] bytes = jsonResponse.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
