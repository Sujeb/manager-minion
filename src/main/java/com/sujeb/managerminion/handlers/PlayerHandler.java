package com.sujeb.managerminion.handlers;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.protocol.GameMode;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;

public class PlayerHandler implements HttpHandler {
    private final Gson gson = new Gson();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!HttpUtils.validateGet(exchange)) return;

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

                            @SuppressWarnings("deprecation")
                            Player playerComp = p.getComponent(Player.getComponentType());
                            if (playerComp != null) {
                                pObj.addProperty("gameMode", playerComp.getGameMode().name());
                            } else {
                                pObj.addProperty("gameMode", (String) null);
                            }

                            array.add(pObj);
                        } catch (Exception e) {
                            // Skip player if data access fails
                        }
                    }
                    return array;
                }, world).join();

                for (int i = 0; i < worldPlayers.size(); i++) {
                    playersArray.add(worldPlayers.get(i));
                }
            }
        }

        HttpUtils.sendResponse(exchange, 200, gson.toJson(playersArray));
    }
}
