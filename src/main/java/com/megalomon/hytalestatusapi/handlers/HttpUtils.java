package com.megalomon.hytalestatusapi.handlers;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class HttpUtils {
    public static boolean isLocalhost(HttpExchange exchange) {
        String remoteAddr = exchange.getRemoteAddress().getAddress().getHostAddress();
        return remoteAddr.equals("127.0.0.1") || remoteAddr.equals("0:0:0:0:0:0:0:1");
    }

    public static void sendResponse(HttpExchange exchange, int code, String response) throws IOException {
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    public static void sendForbidden(HttpExchange exchange) throws IOException {
        sendResponse(exchange, 403, "Forbidden: Access restricted to localhost.");
    }
}
