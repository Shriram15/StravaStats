package com.strava.app.model;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Club {

    private long id;
    private String name;
    private int member_count;

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getMember_count() {
        return member_count;
    }

    @Override
    public String toString() {
        return name + " (" + member_count + " members)";
    }
}
