package com.strava.app.chart;

import java.util.Map;

import javax.swing.JPanel;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;

public class StatsChart {

    public static JPanel createWeeklyChartPanel(Map<String, Double> weekly) {

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        weekly.forEach((week, dist)
                -> dataset.addValue(dist / 1000, "Distance (km)", week));

        JFreeChart chart = ChartFactory.createLineChart(
                "Weekly Distance",
                "Week",
                "Distance (km)",
                dataset
        );

        return new ChartPanel(chart);
    }

    public static JPanel createWeeklyTimeChartPanel(Map<String, Integer> weeklyTime) {

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        weeklyTime.forEach((week, timeSec)
                -> dataset.addValue(timeSec / 60.0, "Time (minutes)", week));

        JFreeChart chart = ChartFactory.createLineChart(
                "Weekly Moving Time",
                "Week",
                "Time (minutes)",
                dataset
        );

        return new ChartPanel(chart);
    }

    public static JPanel createMonthlyChartPanel(Map<String, Double> monthly) {

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        monthly.forEach((month, dist)
                -> dataset.addValue(dist / 1000, "Distance (km)", month));

        JFreeChart chart = ChartFactory.createBarChart(
                "Monthly Distance",
                "Month",
                "Distance (km)",
                dataset
        );

        return new ChartPanel(chart);
    }

    public static JPanel createMonthlyTimeChartPanel(Map<String, Integer> monthlyTime) {

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        monthlyTime.forEach((month, timeSec)
                -> dataset.addValue(timeSec / 60.0, "Time (minutes)", month));

        JFreeChart chart = ChartFactory.createBarChart(
                "Monthly Moving Time",
                "Month",
                "Time (minutes)",
                dataset
        );

        return new ChartPanel(chart);
    }

}
