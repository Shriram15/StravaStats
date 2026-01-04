package com.strava.app.ui;

import java.awt.BorderLayout;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import com.strava.app.api.StravaApiClient;
import com.strava.app.chart.StatsChart;
import com.strava.app.model.Activity;
import com.strava.app.model.Club;
import com.strava.app.service.StatsCalculator;

public class ClubPanel extends JPanel {

    private final StravaApiClient api;
    private final JComboBox<Club> clubBox;
    private final JTabbedPane clubTabs;

    public ClubPanel(StravaApiClient api) {

        this.api = api;
        setLayout(new BorderLayout());

        clubBox = new JComboBox<>();
        clubTabs = new JTabbedPane();

        add(clubBox, BorderLayout.NORTH);
        add(clubTabs, BorderLayout.CENTER);

        loadClubs();

        clubBox.addActionListener(e -> {
            Club club = (Club) clubBox.getSelectedItem();
            if (club != null) {
                loadClubStats(club);
            }
        });
    }

    private void loadClubs() {
        List<Club> clubs = api.getClubs();
        for (Club c : clubs) {
            clubBox.addItem(c);
        }
    }

    private void loadClubStats(Club club) {

        clubTabs.removeAll();

        List<Activity> activities
                = api.getClubActivities(club.getId(), 50);

        clubTabs.add("Weekly Distance",
                StatsChart.createWeeklyChartPanel(
                        StatsCalculator.weeklyDistance(activities)));

        clubTabs.add("Monthly Distance",
                StatsChart.createMonthlyChartPanel(
                        StatsCalculator.monthlyDistance(activities)));
        clubTabs.add(
                "Summary",
                createClubSummaryPanel(activities, club)
        );

        Map<String, Double> leaderboard
                = StatsCalculator.leaderboardByDistance(activities);

        clubTabs.add(
                "Leaderboard",
                createLeaderboardTable(leaderboard)
        );

    }

    private JPanel createClubSummaryPanel(List<Activity> activities, Club club) {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        double totalKm
                = StatsCalculator.totalDistance(activities) / 1000.0;
        int totalMinutes
                = StatsCalculator.totalMovingTime(activities) / 60;

        panel.add(new JLabel("Club: " + club.getName()));
        panel.add(new JLabel("Members: " + club.getMember_count()));
        panel.add(new JLabel(
                String.format("Total Distance: %.2f km", totalKm)));
        panel.add(new JLabel(
                "Total Moving Time: " + totalMinutes + " minutes"));

        return panel;
    }

    private JScrollPane createLeaderboardTable(
            Map<String, Double> leaderboard) {

        String[] cols = {"Athlete", "Distance (km)"};
        DefaultTableModel model
                = new DefaultTableModel(cols, 0);

        leaderboard.forEach((name, meters) -> {
            model.addRow(new Object[]{
                name,
                String.format("%.2f", meters / 1000.0)
            });
        });

        JTable table = new JTable(model);
        table.setEnabled(false);

        return new JScrollPane(table);
    }

}
