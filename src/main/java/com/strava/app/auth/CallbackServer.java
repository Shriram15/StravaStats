package com.strava.app.auth;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import com.sun.net.httpserver.HttpServer;

public class CallbackServer {

    public static void start(OAuthService oauthService) {
        try {
            HttpServer server = HttpServer.create(
                    new InetSocketAddress(9090), 0);

            server.createContext("/callback", exchange -> {

                try {
                    String query = exchange.getRequestURI().getRawQuery();
                    Map<String, String> params = parseQuery(query);

                    String code = params.get("code");

                    if (code == null) {
                        sendResponse(exchange, 400,
                                "Missing authorization code");
                        return;
                    }

                    oauthService.exchangeCodeForToken(code);

                    sendResponse(exchange, 200,
                            "✅ Login successful. You may close this window.");

                } catch (Exception e) {
                    sendResponse(exchange, 500,
                            "❌ Authentication failed. Check console.");
                    System.err.println("OAuth callback failed: " + e.getMessage());
                } finally {
                    server.stop(0);
                }
            });

            server.start();

        } catch (Exception e) {
            throw new RuntimeException("Failed to start callback server", e);
        }
    }

    private static Map<String, String> parseQuery(String query) {
        Map<String, String> map = new HashMap<>();

        if (query == null || query.isEmpty()) return map;

        for (String pair : query.split("&")) {
            String[] parts = pair.split("=", 2);
            if (parts.length == 2) {
                map.put(
                        URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                        URLDecoder.decode(parts[1], StandardCharsets.UTF_8)
                );
            }
        }
        return map;
    }

    private static void sendResponse(
            com.sun.net.httpserver.HttpExchange exchange,
            int status,
            String message) {

        try {
            byte[] bytes = message.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        } catch (Exception ignored) {}
    }
}
