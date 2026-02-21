package com.sujeb.managerminion.handlers;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class HttpUtils {

    public static void sendResponse(HttpExchange exchange, int code, String response) throws IOException {
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    public static void sendJsonError(HttpExchange exchange, int code, String message) throws IOException {
        String json = "{\"error\":\"" + message.replace("\"", "\\\"") + "\",\"code\":" + code + "}";
        sendResponse(exchange, code, json);
    }

    /**
     * Validates that the request method is GET. Returns true if valid, false if rejected.
     */
    public static boolean validateGet(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
            sendJsonError(exchange, 405, "Method Not Allowed");
            return false;
        }
        return true;
    }
}
