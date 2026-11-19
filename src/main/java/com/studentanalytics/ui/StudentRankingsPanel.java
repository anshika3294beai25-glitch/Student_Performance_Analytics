package com.studentanalytics.ui;

import com.studentanalytics.analytics.StreamAnalytics;
import com.studentanalytics.model.StudentPerformance;
import com.studentanalytics.model.Subject;
import com.studentanalytics.service.AnalyticsService;
import com.studentanalytics.service.ReportService;
import com.studentanalytics.service.SubjectService;
import com.studentanalytics.ui.components.CardPanel;
import com.studentanalytics.ui.components.ModernButton;
import com.studentanalytics.ui.components.ModernTable;
import com.studentanalytics.ui.components.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

/**
 * Visual Academic Leaderboard and Rankings panel.
 * Demonstrates:
 * - Deterministic Comparator ranking.
 * - Stream filtering and section partitioning.
 */
public class StudentRankingsPanel extends JPanel {

    private final AnalyticsService analyticsService;
    private final SubjectService subjectService;
    private final ReportService reportService;

    private ModernTable rankingsTable;
    private DefaultTableModel tableModel;

    private JComboBox<String> cmbSectionFilter;
    private JTextField txtSearch;
    private JLabel lblTotalRanked;
    private JLabel lblTieBreakInfo;

    public StudentRankingsPanel(AnalyticsService analyticsService, SubjectService subjectService, ReportService reportService) {
        this.analyticsService = analyticsService;
        this.subjectService = subjectService;
        this.reportService = reportService;

        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        initUI();
        refreshRankings();
    }

    private void initUI() {
        // --- Header ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("Official Student Academic Rankings & Leaderboard");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_MAIN);

        JLabel subtitle = new JLabel("Ranks sorted via Java Comparator with deterministic 3-tier tie breaking policy.");
        subtitle.setFont(UITheme.FONT_REGULAR);
        subtitle.setForeground(UITheme.TEXT_MUTED);

        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 2, 2));
        titleBlock.setOpaque(false);
        titleBlock.add(title);
        titleBlock.add(subtitle);

        ModernButton btnExportRankings = new ModernButton("Export Rankings CSV", ModernButton.ButtonType.SECONDARY);
        btnExportRankings.addActionListener(e -> handleExportCsv());

        headerPanel.add(titleBlock, BorderLayout.WEST);
        headerPanel.add(btnExportRankings, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // --- Center Card ---
        CardPanel mainCard = new CardPanel(12);
        mainCard.setLayout(new BorderLayout(12, 12));

        // Filter bar
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterBar.setOpaque(false);

        JLabel secLbl = new JLabel("Filter Section:");
        secLbl.setFont(UITheme.FONT_BOLD);
        cmbSectionFilter = new JComboBox<>(new String[]{"ALL", "AIML-A", "AIML-B", "AIML-C", "AIML-D"});
        cmbSectionFilter.addActionListener(e -> filterRankings());

        JLabel searchLbl = new JLabel("Search Name/Roll:");
        searchLbl.setFont(UITheme.FONT_BOLD);
        txtSearch = new JTextField(12);
        txtSearch.addActionListener(e -> filterRankings());

        ModernButton btnFilter = new ModernButton("Search", ModernButton.ButtonType.SECONDARY);
        btnFilter.addActionListener(e -> filterRankings());

        ModernButton btnReset = new ModernButton("Reset", ModernButton.ButtonType.SECONDARY);
        btnReset.addActionListener(e -> {
            cmbSectionFilter.setSelectedIndex(0);
            txtSearch.setText("");
            refreshRankings();
        });

        lblTotalRanked = new JLabel("Ranked: 0");
        lblTotalRanked.setFont(UITheme.FONT_BOLD);
        lblTotalRanked.setForeground(UITheme.PRIMARY_BLUE);

        filterBar.add(secLbl);
        filterBar.add(cmbSectionFilter);
        filterBar.add(searchLbl);
        filterBar.add(txtSearch);
        filterBar.add(btnFilter);
        filterBar.add(btnReset);
        filterBar.add(Box.createHorizontalStrut(20));
        filterBar.add(lblTotalRanked);

        mainCard.add(filterBar, BorderLayout.NORTH);

        String[] cols = {"Rank", "Roll Number", "Student Name", "Sec", "Total Marks", "Percentage", "Grade", "GPA", "Status", "Highest Subject", "Lowest Subject"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        rankingsTable = new ModernTable(tableModel);
        mainCard.add(rankingsTable.createScrollPane(), BorderLayout.CENTER);

        // Footer notice explaining tie breaker
        lblTieBreakInfo = new JLabel("ℹ Tie-Breaking Policy: 1. Percentage Descending  →  2. Total Marks Descending  →  3. Roll Number Ascending (Deterministic)");
        lblTieBreakInfo.setFont(UITheme.FONT_SMALL);
        lblTieBreakInfo.setForeground(UITheme.TEXT_MUTED);
        mainCard.add(lblTieBreakInfo, BorderLayout.SOUTH);

        add(mainCard, BorderLayout.CENTER);
    }

    public void refreshRankings() {
        filterRankings();
    }

    private void filterRankings() {
        List<StudentPerformance> list = analyticsService.calculateAllPerformances();

        String sec = (String) cmbSectionFilter.getSelectedItem();
        if (sec != null && !"ALL".equalsIgnoreCase(sec)) {
            list = StreamAnalytics.filterBySection(list, sec);
        }

        String kw = txtSearch.getText().trim().toLowerCase();
        if (!kw.isEmpty()) {
            list = list.stream()
                    .filter(p -> p.getStudent().getName().toLowerCase().contains(kw)
                            || p.getStudent().getRollNumber().toLowerCase().contains(kw))
                    .toList();
        }

        lblTotalRanked.setText("Ranked Students: " + list.size());

        tableModel.setRowCount(0);
        for (StudentPerformance p : list) {
            String highSub = p.getHighestSubject() != null ? (p.getHighestSubject().getCode() + " (" + p.getHighestScore() + ")") : "-";
            String lowSub = p.getLowestSubject() != null ? (p.getLowestSubject().getCode() + " (" + p.getLowestScore() + ")") : "-";

            tableModel.addRow(new Object[]{
                    "#" + p.getRank(),
                    p.getStudent().getRollNumber(),
                    p.getStudent().getName(),
                    p.getStudent().getSection(),
                    String.format("%.1f / %.1f", p.getTotalObtainedMarks(), p.getTotalMaxMarks()),
                    String.format("%.2f%%", p.getPercentage()),
                    p.getGrade(),
                    String.format("%.1f", p.getGpa()),
                    p.isPassed() ? "PASS" : "FAIL",
                    highSub,
                    lowSub
            });
        }
    }

    private void handleExportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("Official_Student_Rankings.csv"));
        int res = chooser.showSaveDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            reportService.exportPerformanceCsvAsync(f,
                    () -> JOptionPane.showMessageDialog(this, "Rankings exported to:\n" + f.getAbsolutePath(), "Export Success", JOptionPane.INFORMATION_MESSAGE),
                    err -> JOptionPane.showMessageDialog(this, "Export Error: " + err.getMessage(), "Error", JOptionPane.ERROR_MESSAGE));
        }
    }
}
