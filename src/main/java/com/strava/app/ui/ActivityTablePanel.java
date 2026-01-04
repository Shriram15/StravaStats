package com.strava.app.ui;

import java.awt.BorderLayout;
import java.util.List;
import java.util.stream.Collectors;

import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import com.strava.app.model.Activity;

public class ActivityTablePanel extends JPanel {

    private final JTable table;
    private final DefaultTableModel model;
    private final List<Activity> allActivities;
    private final TableRowSorter<DefaultTableModel> sorter;

    public ActivityTablePanel(List<Activity> activities) {
        this.allActivities = activities;

        setLayout(new BorderLayout());

        // -------- Top Controls --------
        JPanel topPanel = new JPanel(new BorderLayout());

        // Type filter
        JComboBox<String> typeFilter = new JComboBox<>(
                new String[]{"All", "Run", "Ride"}
        );

        // Search box
        JTextField searchField = new JTextField();
        searchField.setToolTipText("Search activity name...");

        topPanel.add(typeFilter, BorderLayout.WEST);
        topPanel.add(searchField, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        // -------- Table --------
        model = new DefaultTableModel(
                new Object[]{"Name", "Type", "Distance (km)", "Time (min)"},
                0
        ) {
            // Make table non-editable
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // -------- Listeners --------
        typeFilter.addActionListener(e
                -> updateTable((String) typeFilter.getSelectedItem()));

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                applySearch(searchField.getText());
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applySearch(searchField.getText());
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applySearch(searchField.getText());
            }
        });

        // Initial load
        updateTable("All");
    }

    private void updateTable(String type) {
        model.setRowCount(0);

        List<Activity> filtered
                = type.equals("All")
                ? allActivities
                : allActivities.stream()
                        .filter(a -> a.getType().equalsIgnoreCase(type))
                        .collect(Collectors.toList());

        for (Activity a : filtered) {
            model.addRow(new Object[]{
                a.getName(),
                a.getType(),
                String.format("%.2f", a.getDistance() / 1000),
                a.getMovingTime() / 60
            });
        }
    }

    private void applySearch(String query) {
        if (query == null || query.trim().isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + query, 0));
        }
    }
}
