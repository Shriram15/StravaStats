package com.strava.app.model;

import java.time.OffsetDateTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Activity {

    private long id;
    private String name;
    private String type;
    private double distance;
    @JsonProperty("athlete")
    private Athlete athlete;

    @JsonProperty("moving_time")
    private int movingTime;

    @JsonProperty("total_elevation_gain")
    private double totalElevationGain;

    // 🔑 CRITICAL: exact JSON field name
    @JsonProperty("start_date")
    private OffsetDateTime startDate;

    // -------- Getters --------
    public long getId() {
        return id;
    }

    public Athlete getAthlete() {
        return athlete;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public double getDistance() {
        return distance;
    }

    public int getMovingTime() {
        return movingTime;
    }

    public double getTotalElevationGain() {
        return totalElevationGain;
    }

    public OffsetDateTime getStartDate() {
        return startDate;
    }
}
