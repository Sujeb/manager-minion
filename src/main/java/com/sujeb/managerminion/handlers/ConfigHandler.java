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
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import org.bson.BsonDocument;

public class ConfigHandler implements HttpHandler {
    private final Gson gson = new Gson();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!HttpUtils.validateGet(exchange)) return;

        JsonObject root = new JsonObject();

        // Server Config
        try {
            HytaleServerConfig serverConfig = HytaleServer.get().getConfig();
            BsonDocument serverBson = HytaleServerConfig.CODEC.encode(serverConfig, ExtraInfo.THREAD_LOCAL.get())
                    .asDocument();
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

        HttpUtils.sendResponse(exchange, 200, gson.toJson(root));
    }
}
