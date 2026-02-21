package com.sujeb.managerminion.handlers;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.sujeb.managerminion.MinionConfig;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;

public class WorldsHandler implements HttpHandler {
    private final MinionConfig config;
    private final Gson gson = new Gson();

    public WorldsHandler(MinionConfig config) {
        this.config = config;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {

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
        HttpUtils.sendResponse(exchange, 200, jsonResponse);
    }
}
