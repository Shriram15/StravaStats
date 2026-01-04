package com.strava.app.auth;

public class SessionManager {

    private static SessionManager instance;
    private final TokenStore tokenStore = new TokenStore();
    private final OAuthService oauthService = new OAuthService();


    private SessionManager() {}

    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public TokenStore getTokenStore() {
        return tokenStore;
    }

    public boolean isAuthenticated() {
        return tokenStore.getAccessToken() != null && !tokenStore.isExpired();
    }
    public OAuthService getOauthService() {
        return oauthService;
    }
}
