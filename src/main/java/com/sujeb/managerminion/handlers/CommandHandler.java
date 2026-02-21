package com.sujeb.managerminion.handlers;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.console.ConsoleSender;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;
import java.net.URLDecoder;

public class CommandHandler implements HttpHandler {
    private final Gson gson = new Gson();

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            HttpUtils.sendJsonError(exchange, 405, "Method Not Allowed");
            return;
        }

        try {
            String requestBody = new BufferedReader(
                    new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8))
                    .lines().collect(Collectors.joining("\n"));

            String command = null;
            if (requestBody.trim().startsWith("{")) {
                JsonObject json = gson.fromJson(requestBody, JsonObject.class);
                if (json.has("command")) {
                    command = json.get("command").getAsString();
                }
            } else {
                String[] pairs = requestBody.split("&");
                for (String pair : pairs) {
                    String[] parts = pair.split("=");
                    if (parts.length == 2 && URLDecoder.decode(parts[0], StandardCharsets.UTF_8).equals("command")) {
                        command = URLDecoder.decode(parts[1], StandardCharsets.UTF_8);
                        break;
                    }
                }
            }

            if (command == null || command.isEmpty()) {
                HttpUtils.sendJsonError(exchange, 400, "Missing command");
                return;
            }

            HytaleServer.get().getCommandManager().handleCommand(ConsoleSender.INSTANCE, command).join();

            JsonObject response = new JsonObject();
            response.addProperty("status", "success");
            response.addProperty("command", command);

            HttpUtils.sendResponse(exchange, 200, gson.toJson(response));
        } catch (Exception e) {
            HttpUtils.sendJsonError(exchange, 500, e.getMessage());
        }
    }
}
