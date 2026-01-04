package com.strava.app.api;

import java.util.Arrays;
import java.util.List;

import com.strava.app.auth.SessionManager;
import com.strava.app.model.Activity;
import com.strava.app.model.Athlete;
import com.strava.app.model.Club;
import com.strava.app.util.HttpUtil;
import com.strava.app.util.JsonUtil;

public class StravaApiClient {

    private static final String BASE_URL = "https://www.strava.com/api/v3";
    private static final String CLUBS_URL = "https://www.strava.com/api/v3/athlete/clubs";

    private static final String CLUB_ACTIVITIES_URL = "https://www.strava.com/api/v3/clubs/%d/activities";

    private final String accessToken;

    public StravaApiClient(String accessToken) {
        this.accessToken = accessToken;
    }

    // ---------------- Athlete ----------------
    public Athlete getAthlete() {
        String json = HttpUtil.get(BASE_URL + "/athlete", accessToken);
        return JsonUtil.fromJson(json, Athlete.class);
    }

    // ---------------- Clubs ----------------
    public List<Club> getAthleteClubs() {
        String json = HttpUtil.get(BASE_URL + "/athlete/clubs", accessToken);
        Club[] clubs = JsonUtil.fromJson(json, Club[].class);
        return Arrays.asList(clubs);
    }

    // ---------------- Activities ----------------
    public List<Activity> getActivities(int perPage) {
        String url = BASE_URL + "/athlete/activities?per_page=" + perPage;
        String json = HttpUtil.get(url, accessToken);
        Activity[] activities = JsonUtil.fromJson(json, Activity[].class);
        return Arrays.asList(activities);
    }

    public List<Club> getClubs() {

        SessionManager.getInstance()
                .getOauthService()
                .refreshAccessToken();

        String json = HttpUtil.get(
                CLUBS_URL,
                SessionManager.getInstance()
                        .getTokenStore()
                        .getAccessToken()
        );

        return JsonUtil.fromJsonList(json, Club.class);
    }

    public List<Activity> getClubActivities(long clubId, int limit) {

        SessionManager.getInstance()
                .getOauthService()
                .refreshAccessToken();

        String url = String.format(CLUB_ACTIVITIES_URL, clubId)
                + "?per_page=" + limit;

        String json = HttpUtil.get(
                url,
                SessionManager.getInstance()
                        .getTokenStore()
                        .getAccessToken()
        );

        return JsonUtil.fromJsonList(json, Activity.class);
    }

}
