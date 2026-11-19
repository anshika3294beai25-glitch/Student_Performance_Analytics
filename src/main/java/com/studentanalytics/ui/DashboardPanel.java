package com.studentanalytics.ui;

import com.studentanalytics.model.ClassAnalyticsSummary;
import com.studentanalytics.model.StudentPerformance;
import com.studentanalytics.model.Subject;
import com.studentanalytics.model.SubjectStatistics;
import com.studentanalytics.service.AnalyticsService;
import com.studentanalytics.service.ReportService;
import com.studentanalytics.ui.components.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Modern Dashboard view showcasing key academic metrics, dynamic charts, and top performers.
 */
public class DashboardPanel extends JPanel {

    private final AnalyticsService analyticsService;
    private final ReportService reportService;
    private final Consumer<String> navigationCallback;

    // Stat card labels
    private JLabel lblTotalStudents;
    private JLabel lblTotalSubjects;
    private JLabel lblClassAverage;
    private JLabel lblHighestPercentage;
    private JLabel lblPassRate;

    // Custom charts
    private PieChartComponent gradeChart;
    private BarChartComponent subjectAvgChart;

    // Top 5 table
    private ModernTable topStudentsTable;
    private DefaultTableModel tableModel;

    public DashboardPanel(AnalyticsService analyticsService, ReportService reportService, Consumer<String> navigationCallback) {
        this.analyticsService = analyticsService;
        this.reportService = reportService;
        this.navigationCallback = navigationCallback;

        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        initUI();
        refreshData();
    }

    private void initUI() {
        // --- Header Section ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("Academic Performance Dashboard");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_MAIN);

        JLabel subtitle = new JLabel("Real-time academic evaluation metrics for Programming in Java (25CSE0202)");
        subtitle.setFont(UITheme.FONT_REGULAR);
        subtitle.setForeground(UITheme.TEXT_MUTED);

        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 2, 2));
        titleBlock.setOpaque(false);
        titleBlock.add(title);
        titleBlock.add(subtitle);

        JPanel actionBlock = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionBlock.setOpaque(false);

        ModernButton btnAddStudent = new ModernButton("+ Add Student", ModernButton.ButtonType.PRIMARY);
        btnAddStudent.addActionListener(e -> navigationCallback.accept("STUDENT_MANAGEMENT"));

        ModernButton btnEnterMarks = new ModernButton("Enter Marks", ModernButton.ButtonType.SECONDARY);
        btnEnterMarks.addActionListener(e -> navigationCallback.accept("MARKS_MANAGEMENT"));

        ModernButton btnExport = new ModernButton("Export CSV", ModernButton.ButtonType.SUCCESS);
        btnExport.addActionListener(e -> handleExportCsv());

        actionBlock.add(btnAddStudent);
        actionBlock.add(btnEnterMarks);
        actionBlock.add(btnExport);

        headerPanel.add(titleBlock, BorderLayout.WEST);
        headerPanel.add(actionBlock, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // --- Center Content (Scrollable) ---
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);

        // 1. Metric Cards Row
        JPanel statsRow = new JPanel(new GridLayout(1, 5, 12, 12));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        lblTotalStudents = new JLabel("0");
        lblTotalSubjects = new JLabel("0");
        lblClassAverage = new JLabel("0.0%");
        lblHighestPercentage = new JLabel("0.0%");
        lblPassRate = new JLabel("0.0%");

        statsRow.add(createMetricCard("Total Students", lblTotalStudents, new Color(59, 130, 246)));
        statsRow.add(createMetricCard("Total Subjects", lblTotalSubjects, new Color(139, 92, 246)));
        statsRow.add(createMetricCard("Class Average", lblClassAverage, new Color(16, 185, 129)));
        statsRow.add(createMetricCard("Highest Score", lblHighestPercentage, new Color(245, 158, 11)));
        statsRow.add(createMetricCard("Class Pass Rate", lblPassRate, new Color(20, 184, 166)));

        contentPanel.add(statsRow);
        contentPanel.add(Box.createVerticalStrut(16));

        // 2. Charts Row
        JPanel chartsRow = new JPanel(new GridLayout(1, 2, 16, 16));
        chartsRow.setOpaque(false);
        chartsRow.setPreferredSize(new Dimension(0, 260));
        chartsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));

        gradeChart = new PieChartComponent();
        subjectAvgChart = new BarChartComponent();

        chartsRow.add(gradeChart);
        chartsRow.add(subjectAvgChart);

        contentPanel.add(chartsRow);
        contentPanel.add(Box.createVerticalStrut(16));

        // 3. Top 5 Students Table Card
        CardPanel topCard = new CardPanel(12);
        topCard.setLayout(new BorderLayout(8, 8));

        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setOpaque(false);
        JLabel topTitle = new JLabel("Top Performing Students (Leaderboard)");
        topTitle.setFont(UITheme.FONT_SUBTITLE);
        topTitle.setForeground(UITheme.TEXT_MAIN);

        ModernButton btnViewAll = new ModernButton("View Full Rankings →", ModernButton.ButtonType.SECONDARY);
        btnViewAll.addActionListener(e -> navigationCallback.accept("RANKINGS"));

        topHeader.add(topTitle, BorderLayout.WEST);
        topHeader.add(btnViewAll, BorderLayout.EAST);
        topCard.add(topHeader, BorderLayout.NORTH);

        String[] cols = {"Rank", "Roll Number", "Student Name", "Section", "Total Marks", "Percentage", "Grade", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        topStudentsTable = new ModernTable(tableModel);
        topCard.add(topStudentsTable.createScrollPane(), BorderLayout.CENTER);

        contentPanel.add(topCard);

        JScrollPane mainScroll = new JScrollPane(contentPanel);
        mainScroll.setBorder(null);
        mainScroll.setOpaque(false);
        mainScroll.getViewport().setOpaque(false);
        mainScroll.getVerticalScrollBar().setUnitIncrement(16);

        add(mainScroll, BorderLayout.CENTER);
    }

    private CardPanel createMetricCard(String title, JLabel valueLabel, Color accentColor) {
        CardPanel card = new CardPanel(10);
        card.setLayout(new BorderLayout(4, 4));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(UITheme.FONT_SMALL);
        titleLbl.setForeground(UITheme.TEXT_MUTED);

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        valueLabel.setForeground(accentColor);

        JPanel leftAccent = new JPanel();
        leftAccent.setBackground(accentColor);
        leftAccent.setPreferredSize(new Dimension(4, 0));

        card.add(leftAccent, BorderLayout.WEST);
        JPanel inner = new JPanel(new GridLayout(2, 1, 2, 2));
        inner.setOpaque(false);
        inner.add(titleLbl);
        inner.add(valueLabel);
        card.add(inner, BorderLayout.CENTER);

        return card;
    }

    public void refreshData() {
        ClassAnalyticsSummary summary = analyticsService.generateClassSummary();

        lblTotalStudents.setText(String.valueOf(summary.getTotalStudents()));
        lblTotalSubjects.setText(String.valueOf(summary.getTotalSubjects()));
        lblClassAverage.setText(String.format("%.1f%%", summary.getClassAveragePercentage()));
        lblHighestPercentage.setText(String.format("%.1f%%", summary.getHighestPercentage()));
        lblPassRate.setText(String.format("%.1f%%", summary.getClassPassRate()));

        // Update Grade Donut Chart
        gradeChart.setData("Grade Distribution", summary.getGradeDistribution());

        // Update Subject Averages Bar Chart
        Map<String, Double> subjectAvgMap = new LinkedHashMap<>();
        for (Map.Entry<Subject, SubjectStatistics> entry : summary.getSubjectStatisticsMap().entrySet()) {
            subjectAvgMap.put(entry.getKey().getCode(), entry.getValue().getAverageMarks());
        }
        subjectAvgChart.setData("Subject Averages (Marks)", subjectAvgMap, 100.0);

        // Update Top 5 Table
        tableModel.setRowCount(0);
        List<StudentPerformance> top5 = summary.getTopFiveStudents();
        for (StudentPerformance p : top5) {
            tableModel.addRow(new Object[]{
                    "#" + p.getRank(),
                    p.getStudent().getRollNumber(),
                    p.getStudent().getName(),
                    p.getStudent().getSection(),
                    String.format("%.1f / %.1f", p.getTotalObtainedMarks(), p.getTotalMaxMarks()),
                    String.format("%.2f%%", p.getPercentage()),
                    p.getGrade(),
                    p.isPassed() ? "PASS" : "FAIL"
            });
        }
    }

    private void handleExportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("Class_Performance_Report.csv"));
        int res = chooser.showSaveDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            reportService.exportPerformanceCsvAsync(file,
                    () -> JOptionPane.showMessageDialog(this,
                            "CSV report successfully exported to:\n" + file.getAbsolutePath(),
                            "Export Successful", JOptionPane.INFORMATION_MESSAGE),
                    err -> JOptionPane.showMessageDialog(this,
                            "Failed to export CSV: " + err.getMessage(),
                            "Export Error", JOptionPane.ERROR_MESSAGE)
            );
        }
    }
}
