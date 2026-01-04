package com.strava.app;

import java.util.List;

import javax.swing.SwingUtilities;

import com.strava.app.api.StravaApiClient;
import com.strava.app.auth.CallbackServer;
import com.strava.app.auth.OAuthService;
import com.strava.app.auth.SessionManager;
import com.strava.app.auth.TokenStore;
import com.strava.app.model.Activity;
import com.strava.app.model.Athlete;
import com.strava.app.ui.DashboardFrame;

public class Main {

    public static void main(String[] args) {
        try {
            javax.swing.UIManager.setLookAndFeel(
                    javax.swing.UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        OAuthService oauthService = new OAuthService();
        TokenStore store = SessionManager.getInstance().getTokenStore();

        if (store.getAccessToken() == null || store.isExpired()) {
            CallbackServer.start(oauthService);
            oauthService.openLoginPage();
            waitForAuthentication();
        }

        waitForAuthentication();

        String token = SessionManager.getInstance()
                .getTokenStore()
                .getAccessToken();

        StravaApiClient api = new StravaApiClient(token);

        // Get Activities and Athlete Info
        Athlete athlete = api.getAthlete();
        List<Activity> activities = api.getActivities(30);

        // ✅ USE activities HERE
        SwingUtilities.invokeLater(() -> {
            new DashboardFrame(athlete, activities, api).setVisible(true);
        });

    }

    private static void waitForAuthentication() {
        while (!SessionManager.getInstance().isAuthenticated()) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException ignored) {
            }
        }
    }
}
