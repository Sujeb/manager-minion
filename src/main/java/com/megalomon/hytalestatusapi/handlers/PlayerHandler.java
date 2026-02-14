package com.megalomon.hytalestatusapi.handlers;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.protocol.GameMode;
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
import java.util.concurrent.CompletableFuture;

public class PlayerHandler implements HttpHandler {
    private final StatusApiConfig config;
    private final Gson gson = new Gson();

    public PlayerHandler(StatusApiConfig config) {
        this.config = config;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        JsonArray playersArray = new JsonArray();
        Universe universe = Universe.get();

        if (universe != null) {
            for (World world : universe.getWorlds().values()) {
                Collection<PlayerRef> playersSnapshot = world.getPlayerRefs();

                // Fetch player data on the world's server thread to avoid SEVERE log warnings
                JsonArray worldPlayers = CompletableFuture.supplyAsync(() -> {
                    JsonArray array = new JsonArray();
                    for (PlayerRef p : playersSnapshot) {
                        try {
                            JsonObject pObj = new JsonObject();
                            pObj.addProperty("uuid", p.getUuid().toString());
                            pObj.addProperty("name", p.getUsername());
                            pObj.addProperty("world", world.getName());

                            Vector3d pos = p.getTransform().getPosition();
                            JsonObject loc = new JsonObject();
                            loc.addProperty("x", pos.getX());
                            loc.addProperty("y", pos.getY());
                            loc.addProperty("z", pos.getZ());
                            pObj.add("location", loc);

                            // GameMode from Player component - now safe on server thread
                            Player playerComp = p.getComponent(Player.getComponentType());
                            if (playerComp != null) {
                                pObj.addProperty("gameMode", playerComp.getGameMode().name());
                            } else {
                                pObj.addProperty("gameMode", (String) null);
                            }

                            array.add(pObj);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    return array;
                }, world).join();

                for (int i = 0; i < worldPlayers.size(); i++) {
                    playersArray.add(worldPlayers.get(i));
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
