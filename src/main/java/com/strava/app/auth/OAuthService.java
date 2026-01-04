package com.strava.app.auth;

import java.awt.Desktop;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import com.strava.app.config.AppConfig;
import com.strava.app.util.HttpUtil;
import com.strava.app.util.JsonUtil;

public class OAuthService {

    private static final HttpClient client = HttpClient.newHttpClient();

    // Step 1: Open Strava login
    public void openLoginPage() {
        try {
            String url = AppConfig.get("strava.auth.url")
                    + "?client_id=" + AppConfig.get("strava.client.id")
                    + "&response_type=code"
                    + "&redirect_uri=" + URLEncoder.encode(
                            AppConfig.get("strava.redirect.uri"),
                            StandardCharsets.UTF_8)
                    + "&scope=read,activity:read_all";

            Desktop.getDesktop().browse(new URI(url));
        } catch (Exception e) {
            throw new RuntimeException("Failed to open Strava login", e);
        }
    }

    // Step 2: Exchange code for token
    public void exchangeCodeForToken(String code) {
        try {
            String body
                    = "client_id=" + AppConfig.get("strava.client.id")
                    + "&client_secret=" + AppConfig.get("strava.client.secret")
                    + "&code=" + code
                    + "&grant_type=authorization_code";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(AppConfig.get("strava.token.url")))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            String response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            ).body();

            Map<?, ?> json = JsonUtil.fromJson(response, Map.class);

            String accessToken = (String) json.get("access_token");
            String refreshToken = (String) json.get("refresh_token");
            Number expiresAt = (Number) json.get("expires_at");

            TokenStore store = SessionManager.getInstance().getTokenStore();
            store.setAccessToken(accessToken);
            store.setRefreshToken(refreshToken);
            store.setExpiresAt(expiresAt.longValue());

        } catch (Exception e) {
            throw new RuntimeException("Token exchange failed", e);
        }
    }

    // Step 3: Refresh token automatically
    public void refreshAccessToken() {

        TokenStore store = SessionManager.getInstance().getTokenStore();

        if (!store.isExpired()) {
            return;
        }

        String body
                = "client_id=" + AppConfig.get("strava.client.id")
                + "&client_secret=" + AppConfig.get("strava.client.secret")
                + "&grant_type=refresh_token"
                + "&refresh_token=" + store.getRefreshToken();

        try {
            String response = HttpUtil.post(
                    AppConfig.get("strava.token.url"),
                    body
            );

            TokenResponse tokenResponse
                    = JsonUtil.fromJson(response, TokenResponse.class);

            store.setAccessToken(tokenResponse.getAccess_token());
            store.setRefreshToken(tokenResponse.getRefresh_token());
            store.setExpiresAt(tokenResponse.getExpires_at());

        } catch (Exception e) {
            throw new RuntimeException("Token refresh failed", e);
        }
    }
}
