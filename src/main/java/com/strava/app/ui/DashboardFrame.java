package com.strava.app.ui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JToolBar;
import javax.swing.SwingConstants;

import com.strava.app.api.StravaApiClient;
import com.strava.app.chart.StatsChart;
import com.strava.app.model.Activity;
import com.strava.app.model.Athlete;
import com.strava.app.service.ActivityFilter;
import com.strava.app.service.CsvExportService;
import com.strava.app.service.StatsCalculator;

public class DashboardFrame extends JFrame {

    private final List<Activity> allActivities;
    private List<Activity> currentActivities;
    private JTabbedPane tabs;
    private final StravaApiClient api;


    public DashboardFrame(
            Athlete athlete,
            List<Activity> activities,
            StravaApiClient api) {

        this.allActivities = activities;
        this.api = api;
        this.currentActivities = activities;

        setTitle("Strava Stats Dashboard");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // -------- Header --------
        JLabel header = new JLabel(
                athlete.getFirstname() + " " + athlete.getLastname(),
                SwingConstants.CENTER
        );
        header.setFont(new Font("Segoe UI", Font.BOLD, 26));
        header.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        add(header, BorderLayout.NORTH);

        JComboBox<String> rangeBox = new JComboBox<>(
                new String[]{"Last 7 Days", "Last 30 Days", "Last 90 Days", "All"}
        );
        rangeBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JButton exportBtn = new JButton("Export CSV");
        exportBtn.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        // -------- Toolbar --------
        JToolBar toolBar = new JToolBar();
        toolBar.setBorder(
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        );

        toolBar.setFloatable(false);

        toolBar.add(new JLabel(" Range: "));
        toolBar.add(rangeBox);
        toolBar.addSeparator();

        toolBar.add(exportBtn);
        toolBar.addSeparator();

        // Refresh button
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        refreshBtn.addActionListener(e -> refreshTabs(allActivities));
        toolBar.add(refreshBtn);

        add(toolBar, BorderLayout.PAGE_START);

        // -------- Date Range Selector --------
        rangeBox.addActionListener(e -> {
            String selected = (String) rangeBox.getSelectedItem();
            int days = switch (selected) {
                case "Last 7 Days" ->
                    7;
                case "Last 30 Days" ->
                    30;
                case "Last 90 Days" ->
                    90;
                default ->
                    -1;
            };

            refreshTabs(ActivityFilter.filterByDays(allActivities, days));
        });

        // -------- Tabs --------
        tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabs.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        refreshTabs(allActivities);
        add(tabs, BorderLayout.CENTER);
        // -------- Export Button --------

        exportBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Save CSV");

            int choice = chooser.showSaveDialog(this);
            if (choice == JFileChooser.APPROVE_OPTION) {
                try {
                    String basePath = chooser.getSelectedFile().getAbsolutePath();

                    CsvExportService.exportActivities(
                            currentActivities, basePath + "_activities.csv");

                    CsvExportService.exportSummary(
                            currentActivities, basePath + "_summary.csv");

                    JOptionPane.showMessageDialog(this,
                            "CSV exported successfully!");

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this,
                            "Export failed: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });

    }

    private void refreshTabs(List<Activity> activities) {
        this.currentActivities = activities;

        tabs.removeAll();

        tabs.add("Summary", createSummaryPanel(activities));

        tabs.add("Weekly Distance",
                StatsChart.createWeeklyChartPanel(
                        StatsCalculator.weeklyDistance(activities)));

        tabs.add("Weekly Time",
                StatsChart.createWeeklyTimeChartPanel(
                        StatsCalculator.weeklyTime(activities)));

        tabs.add("Monthly Distance",
                StatsChart.createMonthlyChartPanel(
                        StatsCalculator.monthlyDistance(activities)));

        tabs.add("Monthly Time",
                StatsChart.createMonthlyTimeChartPanel(
                        StatsCalculator.monthlyTime(activities)));

        tabs.add("Activities", new ActivityTablePanel(activities));
        tabs.add("Club", new ClubPanel(api));

    }

    // -------- Summary Panel --------
    private JPanel createSummaryPanel(List<Activity> activities) {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        double totalKm = StatsCalculator.totalDistance(activities) / 1000;
        int totalTimeMin = StatsCalculator.totalMovingTime(activities) / 60;

        JLabel dist = new JLabel(
                "Total Distance: " + String.format("%.2f km", totalKm));
        dist.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JLabel time = new JLabel(
                "Total Moving Time: " + totalTimeMin + " minutes");
        time.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        panel.add(dist);
        panel.add(javax.swing.Box.createVerticalStrut(10));
        panel.add(time);

        panel.setBorder(
                BorderFactory.createEmptyBorder(20, 30, 20, 30)
        );

        return panel;
    }
}
