package com.megalomon.hytalestatusapi.handlers;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.console.ConsoleSender;
import com.megalomon.hytalestatusapi.StatusApiConfig;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;
import java.net.URLDecoder;

public class CommandHandler implements HttpHandler {
    private final StatusApiConfig config;
    private final Gson gson = new Gson();

    public CommandHandler(StatusApiConfig config) {
        this.config = config;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // Strict Localhost Check
        if (!HttpUtils.isLocalhost(exchange)) {
            HttpUtils.sendForbidden(exchange);
            return;
        }

        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            String response = "405 Method Not Allowed";
            exchange.sendResponseHeaders(405, response.length());
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response.getBytes(StandardCharsets.UTF_8));
            }
            return;
        }

        try {
            String requestBody = new BufferedReader(
                    new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8))
                    .lines().collect(Collectors.joining("\n"));

            String command = null;
            if (requestBody.trim().startsWith("{")) {
                // JSON
                JsonObject json = gson.fromJson(requestBody, JsonObject.class);
                if (json.has("command")) {
                    command = json.get("command").getAsString();
                }
            } else {
                // Form-urlencoded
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
                String response = "400 Bad Request: Missing command";
                exchange.sendResponseHeaders(400, response.length());
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(response.getBytes(StandardCharsets.UTF_8));
                }
                return;
            }

            // Execute command
            // Hytale's CommandManager uses handleCommand which returns a CompletableFuture
            // We join() to wait for completion (or at least dispatch)
            HytaleServer.get().getCommandManager().handleCommand(ConsoleSender.INSTANCE, command).join();

            // Assuming success if no exception thrown by join()
            boolean success = true;

            JsonObject response = new JsonObject();
            response.addProperty("status", success ? "success" : "failed");
            response.addProperty("command", command);

            String jsonResponse = gson.toJson(response);
            byte[] bytes = jsonResponse.getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        } catch (Exception e) {
            String response = "500 Internal Server Error: " + e.getMessage();
            exchange.sendResponseHeaders(500, response.length());
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response.getBytes(StandardCharsets.UTF_8));
            }
            e.printStackTrace();
        }
    }
}
