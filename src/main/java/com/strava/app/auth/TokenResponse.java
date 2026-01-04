package com.strava.app.auth;

public class TokenResponse {

    private String access_token;
    private String refresh_token;
    private long expires_at;

    public String getAccess_token() {
        return access_token;
    }

    public String getRefresh_token() {
        return refresh_token;
    }

    public long getExpires_at() {
        return expires_at;
    }
}
