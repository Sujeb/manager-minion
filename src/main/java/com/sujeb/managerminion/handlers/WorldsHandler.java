package com.sujeb.managerminion.handlers;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;

public class WorldsHandler implements HttpHandler {
    private final Gson gson = new Gson();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!HttpUtils.validateGet(exchange)) return;

        JsonArray worldsArray = new JsonArray();
        Universe universe = Universe.get();

        if (universe != null) {
            for (World world : universe.getWorlds().values()) {
                JsonObject worldObj = new JsonObject();
                worldObj.addProperty("name", world.getName());
                worldObj.addProperty("players", world.getPlayerCount());
                worldObj.addProperty("tps", world.getTps());
                worldObj.addProperty("gameMode", world.getWorldConfig().getGameMode().name());
                worldObj.addProperty("gameTime", world.getWorldConfig().getGameTime().toString());
                worldObj.addProperty("isTicking", world.isTicking());
                worldObj.addProperty("isPaused", world.isPaused());
                worldsArray.add(worldObj);
            }
        }

        JsonObject root = new JsonObject();
        root.add("worlds", worldsArray);

        HttpUtils.sendResponse(exchange, 200, gson.toJson(root));
    }
}
