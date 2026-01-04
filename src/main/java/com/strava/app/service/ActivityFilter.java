package com.strava.app.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import com.strava.app.model.Activity;

public class ActivityFilter {

    public static List<Activity> filterByDays(
            List<Activity> activities, int days) {

        if (days <= 0) return activities;

        LocalDate cutoff = LocalDate.now().minusDays(days);

        return activities.stream()
                .filter(a ->
                        a.getStartDate()
                         .toLocalDate()
                         .isAfter(cutoff))
                .collect(Collectors.toList());
    }
}
