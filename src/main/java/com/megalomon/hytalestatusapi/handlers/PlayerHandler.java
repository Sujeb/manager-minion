package com.megalomon.hytalestatusapi.handlers;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.megalomon.hytalestatusapi.StatusApiConfig;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.UUID;

public class PlayerHandler implements HttpHandler {
    private final StatusApiConfig config;
    private final Gson gson = new Gson();

    public PlayerHandler(StatusApiConfig config) {
        this.config = config;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // Strict Localhost Check
        if (!HttpUtils.isLocalhost(exchange)) {
            HttpUtils.sendForbidden(exchange);
            return;
        }

        JsonArray playersArray = new JsonArray();
        Universe universe = Universe.get();

        if (universe != null) {
            for (World world : universe.getWorlds().values()) {
                Collection<PlayerRef> players = world.getPlayerRefs();
                for (PlayerRef p : players) {
                    try {
                        JsonObject pObj = new JsonObject();
                        pObj.addProperty("uuid", p.getUuid().toString());
                        pObj.addProperty("name", p.getUsername());
                        pObj.addProperty("world", world.getName());

                        // Use getTransform().getPosition() directly
                        Vector3d pos = p.getTransform().getPosition();
                        JsonObject loc = new JsonObject();
                        loc.addProperty("x", pos.getX());
                        loc.addProperty("y", pos.getY());
                        loc.addProperty("z", pos.getZ());
                        pObj.add("location", loc);

                        // Inventory via Holder -> Player component
                        if (p.getHolder() != null) {
                            // This might require more complex handling if Player component is not directly
                            // accessible this way
                            // For now, omitting inventory detail to ensure build stability unless
                            // explicitly requested
                            // and verified
                        }

                        playersArray.add(pObj);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }

        String jsonResponse = gson.toJson(playersArray);
        byte[] bytes = jsonResponse.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
