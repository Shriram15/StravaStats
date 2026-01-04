package com.strava.app.service;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

import com.strava.app.model.Activity;

public class CsvExportService {

    public static void exportActivities(List<Activity> activities, String filePath)
            throws IOException {

        try (FileWriter writer = new FileWriter(filePath)) {

            writer.append("Name,Type,Distance_km,Time_min\n");

            for (Activity a : activities) {
                writer.append(escape(a.getName())).append(",");
                writer.append(a.getType()).append(",");
                writer.append(String.format("%.2f", a.getDistance() / 1000)).append(",");
                writer.append(String.valueOf(a.getMovingTime() / 60)).append("\n");
            }
        }
    }

    public static void exportSummary(List<Activity> activities, String filePath)
            throws IOException {

        double totalKm = StatsCalculator.totalDistance(activities) / 1000;
        int totalTimeMin = StatsCalculator.totalMovingTime(activities) / 60;

        try (FileWriter writer = new FileWriter(filePath)) {
            writer.append("Metric,Value\n");
            writer.append("Total Distance (km),")
                  .append(String.format("%.2f", totalKm)).append("\n");
            writer.append("Total Moving Time (min),")
                  .append(String.valueOf(totalTimeMin)).append("\n");
        }
    }

    private static String escape(String value) {
        if (value.contains(",") || value.contains("\"")) {
            value = value.replace("\"", "\"\"");
            return "\"" + value + "\"";
        }
        return value;
    }
}
