package com.sujeb.managerminion.handlers;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.hypixel.hytale.codec.ExtraInfo;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.HytaleServerConfig;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.WorldConfig;
import com.sujeb.managerminion.MinionConfig;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import org.bson.BsonDocument;

public class ConfigHandler implements HttpHandler {
    private final MinionConfig config;
    private final Gson gson = new Gson();

    public ConfigHandler(MinionConfig config) {
        this.config = config;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        JsonObject root = new JsonObject();

        // Server Config
        try {
            HytaleServerConfig serverConfig = HytaleServer.get().getConfig();
            BsonDocument serverBson = HytaleServerConfig.CODEC.encode(serverConfig, ExtraInfo.THREAD_LOCAL.get())
                    .asDocument();
            // Convert BSON JSON string to Gson JsonObject to embed it cleanly
            root.add("server", JsonParser.parseString(serverBson.toJson()));
        } catch (Exception e) {
            root.addProperty("server_error", e.getMessage());
        }

        // World Configs
        JsonObject worldsConfig = new JsonObject();
        Universe universe = Universe.get();
        if (universe != null) {
            for (World world : universe.getWorlds().values()) {
                try {
                    WorldConfig worldConfig = world.getWorldConfig();
                    BsonDocument worldBson = WorldConfig.CODEC.encode(worldConfig, ExtraInfo.THREAD_LOCAL.get())
                            .asDocument();
                    worldsConfig.add(world.getName(), JsonParser.parseString(worldBson.toJson()));
                } catch (Exception e) {
                    JsonObject err = new JsonObject();
                    err.addProperty("error", e.getMessage());
                    worldsConfig.add(world.getName(), err);
                }
            }
        }
        root.add("worlds", worldsConfig);

        String jsonResponse = gson.toJson(root);
        HttpUtils.sendResponse(exchange, 200, jsonResponse);
    }
}
