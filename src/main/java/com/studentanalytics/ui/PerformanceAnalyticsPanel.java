package com.studentanalytics.ui;

import com.studentanalytics.model.*;
import com.studentanalytics.service.AnalyticsService;
import com.studentanalytics.service.SubjectService;
import com.studentanalytics.ui.components.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Advanced Performance Analytics view providing deep statistical insight,
 * section breakdowns, subject standard deviations, and visual distributions.
 */
public class PerformanceAnalyticsPanel extends JPanel {

    private final AnalyticsService analyticsService;
    private final SubjectService subjectService;

    // Charts
    private PieChartComponent passFailChart;
    private BarChartComponent sectionAvgChart;
    private BarChartComponent subjectStatsChart;

    // Subject statistics table
    private ModernTable statsTable;
    private DefaultTableModel statsTableModel;

    // Performance highlight labels
    private JLabel lblHighestPerformer;
    private JLabel lblLowestPerformer;
    private JLabel lblDistinctionCount;
    private JLabel lblPassPercentage;

    public PerformanceAnalyticsPanel(AnalyticsService analyticsService, SubjectService subjectService) {
        this.analyticsService = analyticsService;
        this.subjectService = subjectService;

        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        initUI();
        refreshAnalytics();
    }

    private void initUI() {
        // --- Header ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("Academic Performance & Statistical Analytics");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_MAIN);

        JLabel subtitle = new JLabel("In-depth statistical distribution, section comparisons, and standard deviation breakdown.");
        subtitle.setFont(UITheme.FONT_REGULAR);
        subtitle.setForeground(UITheme.TEXT_MUTED);

        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 2, 2));
        titleBlock.setOpaque(false);
        titleBlock.add(title);
        titleBlock.add(subtitle);

        ModernButton btnRefresh = new ModernButton("Refresh Analytics", ModernButton.ButtonType.SECONDARY);
        btnRefresh.addActionListener(e -> refreshAnalytics());

        headerPanel.add(titleBlock, BorderLayout.WEST);
        headerPanel.add(btnRefresh, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // --- Center Content (Scrollable) ---
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);

        // 1. Highlight Cards Row
        JPanel highlightRow = new JPanel(new GridLayout(1, 4, 12, 12));
        highlightRow.setOpaque(false);
        highlightRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        lblHighestPerformer = new JLabel("-");
        lblLowestPerformer = new JLabel("-");
        lblDistinctionCount = new JLabel("0");
        lblPassPercentage = new JLabel("0.0%");

        highlightRow.add(createHighlightCard("Highest Class Performer", lblHighestPerformer, UITheme.SUCCESS_GREEN));
        highlightRow.add(createHighlightCard("Lowest Class Performer", lblLowestPerformer, UITheme.DANGER_RED));
        highlightRow.add(createHighlightCard("Distinction Scorers (≥90%)", lblDistinctionCount, UITheme.PRIMARY_BLUE));
        highlightRow.add(createHighlightCard("Overall Class Pass Rate", lblPassPercentage, UITheme.PURPLE_ACCENT));

        contentPanel.add(highlightRow);
        contentPanel.add(Box.createVerticalStrut(16));

        // 2. Charts Row
        JPanel chartsRow = new JPanel(new GridLayout(1, 2, 16, 16));
        chartsRow.setOpaque(false);
        chartsRow.setPreferredSize(new Dimension(0, 260));
        chartsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));

        passFailChart = new PieChartComponent();
        sectionAvgChart = new BarChartComponent();
        sectionAvgChart.setBarGradient(new Color(139, 92, 246), new Color(192, 132, 252));

        chartsRow.add(passFailChart);
        chartsRow.add(sectionAvgChart);

        contentPanel.add(chartsRow);
        contentPanel.add(Box.createVerticalStrut(16));

        // 3. Subject-wise Statistics Table Card
        CardPanel tableCard = new CardPanel(12);
        tableCard.setLayout(new BorderLayout(8, 8));

        JLabel tableTitle = new JLabel("Subject-Wise Comprehensive Statistical Breakdown");
        tableTitle.setFont(UITheme.FONT_SUBTITLE);
        tableTitle.setForeground(UITheme.TEXT_MAIN);
        tableCard.add(tableTitle, BorderLayout.NORTH);

        String[] cols = {"Code", "Subject Name", "Max", "Passing", "Enrolled", "Appeared", "Absent", "Average", "Highest", "Lowest", "Std Dev", "Pass Rate"};
        statsTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        statsTable = new ModernTable(statsTableModel);
        tableCard.add(statsTable.createScrollPane(), BorderLayout.CENTER);

        contentPanel.add(tableCard);

        JScrollPane mainScroll = new JScrollPane(contentPanel);
        mainScroll.setBorder(null);
        mainScroll.setOpaque(false);
        mainScroll.getViewport().setOpaque(false);
        mainScroll.getVerticalScrollBar().setUnitIncrement(16);

        add(mainScroll, BorderLayout.CENTER);
    }

    private CardPanel createHighlightCard(String title, JLabel label, Color accent) {
        CardPanel card = new CardPanel(10);
        card.setLayout(new BorderLayout(4, 4));

        JLabel t = new JLabel(title);
        t.setFont(UITheme.FONT_SMALL);
        t.setForeground(UITheme.TEXT_MUTED);

        label.setFont(new Font("SansSerif", Font.BOLD, 17));
        label.setForeground(accent);

        JPanel leftStripe = new JPanel();
        leftStripe.setBackground(accent);
        leftStripe.setPreferredSize(new Dimension(4, 0));

        card.add(leftStripe, BorderLayout.WEST);
        JPanel p = new JPanel(new GridLayout(2, 1, 2, 2));
        p.setOpaque(false);
        p.add(t);
        p.add(label);
        card.add(p, BorderLayout.CENTER);

        return card;
    }

    public void refreshAnalytics() {
        ClassAnalyticsSummary summary = analyticsService.generateClassSummary();
        java.util.List<StudentPerformance> ranked = summary.getRankedStudents();

        if (!ranked.isEmpty()) {
            StudentPerformance top = ranked.get(0);
            StudentPerformance btm = ranked.get(ranked.size() - 1);

            lblHighestPerformer.setText(String.format("%s (%.1f%%)", top.getStudent().getName(), top.getPercentage()));
            lblLowestPerformer.setText(String.format("%s (%.1f%%)", btm.getStudent().getName(), btm.getPercentage()));

            long distCount = ranked.stream().filter(p -> p.getPercentage() >= 90.0).count();
            lblDistinctionCount.setText(String.valueOf(distCount));
            lblPassPercentage.setText(String.format("%.1f%%", summary.getClassPassRate()));
        } else {
            lblHighestPerformer.setText("-");
            lblLowestPerformer.setText("-");
            lblDistinctionCount.setText("0");
            lblPassPercentage.setText("0.0%");
        }

        // Pass/Fail Donut Chart
        Map<String, Long> passFailMap = new LinkedHashMap<>();
        passFailMap.put("Passed", (long) summary.getTotalPassed());
        passFailMap.put("Failed", (long) summary.getTotalFailed());
        passFailChart.setData("Pass / Fail Distribution", passFailMap);

        // Section Averages Bar Chart
        sectionAvgChart.setData("Average Percentage by Section", summary.getSectionAverages(), 100.0);

        // Subject Stats Table
        statsTableModel.setRowCount(0);
        for (Map.Entry<Subject, SubjectStatistics> entry : summary.getSubjectStatisticsMap().entrySet()) {
            Subject sub = entry.getKey();
            SubjectStatistics st = entry.getValue();

            statsTableModel.addRow(new Object[]{
                    sub.getCode(),
                    sub.getName(),
                    sub.getMaxMarks(),
                    sub.getPassingMarks(),
                    st.getTotalEnrolled(),
                    st.getTotalAppeared(),
                    st.getTotalAbsent(),
                    String.format("%.2f", st.getAverageMarks()),
                    String.format("%.1f", st.getHighestScore()),
                    String.format("%.1f", st.getLowestScore()),
                    String.format("%.2f", st.getStandardDeviation()),
                    String.format("%.1f%%", st.getPassRatePercentage())
            });
        }
    }
}
