package com.strava.app.service;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import com.strava.app.model.Activity;

public class StatsCalculator {

    public static double totalDistance(List<Activity> activities) {
        return activities.stream()
                .mapToDouble(Activity::getDistance)
                .sum();
    }

    public static int totalMovingTime(List<Activity> activities) {
        return activities.stream()
                .mapToInt(Activity::getMovingTime)
                .sum();
    }

    public static double totalElevation(List<Activity> activities) {
        return activities.stream()
                .mapToDouble(Activity::getTotalElevationGain)
                .sum();
    }

    public static Map<String, Double> distanceByType(List<Activity> activities) {
        Map<String, Double> map = new HashMap<>();

        for (Activity a : activities) {
            map.put(
                    a.getType(),
                    map.getOrDefault(a.getType(), 0.0) + a.getDistance()
            );
        }
        return map;
    }

    public static Map<String, Double> weeklyDistance(List<Activity> activities) {

        Map<String, Double> temp = new HashMap<>();
        WeekFields weekFields = WeekFields.of(Locale.getDefault());

        for (Activity a : activities) {
            if (a.getStartDate() == null) {
                continue;
            }

            LocalDate date = a.getStartDate().toLocalDate();
            int week = date.get(weekFields.weekOfWeekBasedYear());
            int year = date.getYear();

            String key = String.format("%04d-W%02d", year, week);

            temp.put(
                    key,
                    temp.getOrDefault(key, 0.0) + (a.getDistance() / 1000.0)
            );
        }

        return new TreeMap<>(temp);
    }

    public static Map<String, Integer> weeklyTime(List<Activity> activities) {

        Map<String, Integer> temp = new HashMap<>();
        WeekFields weekFields = WeekFields.of(Locale.getDefault());

        for (Activity a : activities) {
            if (a.getStartDate() == null) {
                continue;
            }

            LocalDate date = a.getStartDate().toLocalDate();
            int week = date.get(weekFields.weekOfWeekBasedYear());
            int year = date.getYear();

            String key = String.format("%04d-W%02d", year, week);

            temp.put(
                    key,
                    temp.getOrDefault(key, 0) + a.getMovingTime()
            );
        }

        return new TreeMap<>(temp);
    }

    public static Map<String, Double> monthlyDistance(List<Activity> activities) {

        Map<String, Double> temp = new HashMap<>();

        for (Activity a : activities) {
            if (a.getStartDate() == null) {
                continue;
            }

            LocalDate date = a.getStartDate().toLocalDate();
            String key = String.format(
                    "%04d-%02d",
                    date.getYear(),
                    date.getMonthValue()
            );

            temp.put(
                    key,
                    temp.getOrDefault(key, 0.0) + (a.getDistance()/1000.0)
            );
        }

        return new TreeMap<>(temp);
    }

    public static Map<String, Integer> monthlyTime(List<Activity> activities) {

        Map<String, Integer> temp = new HashMap<>();

        for (Activity a : activities) {
            if (a.getStartDate() == null) {
                continue;
            }

            LocalDate date = a.getStartDate().toLocalDate();
            String key = String.format(
                    "%04d-%02d",
                    date.getYear(),
                    date.getMonthValue()
            );

            temp.put(
                    key,
                    temp.getOrDefault(key, 0) + a.getMovingTime()
            );
        }

        return new TreeMap<>(temp); // ascending order
    }

    public static Map<String, Double> leaderboardByDistance(
            List<Activity> activities) {

        Map<String, Double> totals = new HashMap<>();

        for (Activity a : activities) {
            if (a.getAthlete() == null) {
                continue;
            }

            String name = a.getAthlete().getFirstname()
                    + " " + a.getAthlete().getLastname();

            totals.put(
                    name,
                    totals.getOrDefault(name, 0.0) + a.getDistance()
            );
        }

        // sort descending
        return totals.entrySet()
                .stream()
                .sorted(Map.Entry.<String, Double>comparingByValue()
                        .reversed())
                .collect(
                        LinkedHashMap::new,
                        (m, e) -> m.put(e.getKey(), e.getValue()),
                        Map::putAll
                );
    }

}
