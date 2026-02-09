package com.megalomon.hytalestatusapi.handlers;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.hypixel.hytale.codec.ExtraInfo;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.HytaleServerConfig;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.WorldConfig;
import com.megalomon.hytalestatusapi.StatusApiConfig;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import org.bson.BsonDocument;

public class ConfigHandler implements HttpHandler {
    private final StatusApiConfig config;
    private final Gson gson = new Gson();

    public ConfigHandler(StatusApiConfig config) {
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

        // Server Config
        try {
            HytaleServerConfig serverConfig = HytaleServer.get().getConfig();
            BsonDocument serverBson = HytaleServerConfig.CODEC.encode(serverConfig, ExtraInfo.THREAD_LOCAL.get()).asDocument();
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
                    BsonDocument worldBson = WorldConfig.CODEC.encode(worldConfig, ExtraInfo.THREAD_LOCAL.get()).asDocument();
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
        byte[] bytes = jsonResponse.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
