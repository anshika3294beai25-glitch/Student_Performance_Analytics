package com.studentanalytics.ui;

import com.studentanalytics.model.Mark;
import com.studentanalytics.model.Student;
import com.studentanalytics.model.StudentPerformance;
import com.studentanalytics.model.Subject;
import com.studentanalytics.service.AnalyticsService;
import com.studentanalytics.service.StudentService;
import com.studentanalytics.service.SubjectService;
import com.studentanalytics.ui.components.CardPanel;
import com.studentanalytics.ui.components.ModernButton;
import com.studentanalytics.ui.components.ModernTable;
import com.studentanalytics.ui.components.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Visual Student Comparison panel comparing two students across all metrics and subjects.
 */
public class StudentComparisonPanel extends JPanel {

    private final StudentService studentService;
    private final SubjectService subjectService;
    private final AnalyticsService analyticsService;

    private JComboBox<StudentItem> cmbStudentA;
    private JComboBox<StudentItem> cmbStudentB;

    // Side-by-side metric labels
    private JLabel lblNameA, lblNameB;
    private JLabel lblRollA, lblRollB;
    private JLabel lblSecA, lblSecB;
    private JLabel lblTotalA, lblTotalB;
    private JLabel lblPercentA, lblPercentB;
    private JLabel lblGradeA, lblGradeB;
    private JLabel lblRankA, lblRankB;
    private JLabel lblOutcome;

    private ModernTable diffTable;
    private DefaultTableModel diffTableModel;

    private static class StudentItem {
        final Student student;
        StudentItem(Student s) { this.student = s; }
        @Override public String toString() { return student.getRollNumber() + " - " + student.getName(); }
    }

    public StudentComparisonPanel(StudentService studentService, SubjectService subjectService, AnalyticsService analyticsService) {
        this.studentService = studentService;
        this.subjectService = subjectService;
        this.analyticsService = analyticsService;

        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        initUI();
        refreshDropdowns();
    }

    private void initUI() {
        // --- Header ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("Student Comparative Analysis");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_MAIN);

        JLabel subtitle = new JLabel("Direct side-by-side evaluation of two students across subject marks, percentages, and ranks.");
        subtitle.setFont(UITheme.FONT_REGULAR);
        subtitle.setForeground(UITheme.TEXT_MUTED);

        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 2, 2));
        titleBlock.setOpaque(false);
        titleBlock.add(title);
        titleBlock.add(subtitle);

        headerPanel.add(titleBlock, BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);

        // --- Center Panel ---
        JPanel centerPanel = new JPanel(new BorderLayout(16, 16));
        centerPanel.setOpaque(false);

        // Selection Toolbar Card
        CardPanel selectCard = new CardPanel(12);
        selectCard.setLayout(new FlowLayout(FlowLayout.LEFT, 16, 8));

        JLabel l1 = new JLabel("Select Student A:");
        l1.setFont(UITheme.FONT_BOLD);
        cmbStudentA = new JComboBox<>();

        JLabel l2 = new JLabel("Select Student B:");
        l2.setFont(UITheme.FONT_BOLD);
        cmbStudentB = new JComboBox<>();

        ModernButton btnCompare = new ModernButton("Compare Students", ModernButton.ButtonType.PRIMARY);
        btnCompare.addActionListener(e -> performComparison());

        selectCard.add(l1);
        selectCard.add(cmbStudentA);
        selectCard.add(l2);
        selectCard.add(cmbStudentB);
        selectCard.add(btnCompare);

        centerPanel.add(selectCard, BorderLayout.NORTH);

        // Comparison Body: Top metrics side-by-side + Bottom difference table
        JPanel bodyPanel = new JPanel(new BorderLayout(16, 16));
        bodyPanel.setOpaque(false);

        // Metrics Grid (Student A vs Student B)
        JPanel cardsGrid = new JPanel(new GridLayout(1, 2, 16, 0));
        cardsGrid.setOpaque(false);

        CardPanel cardA = createStudentCard("Student A (Primary)", true);
        CardPanel cardB = createStudentCard("Student B (Secondary)", false);

        cardsGrid.add(cardA);
        cardsGrid.add(cardB);

        bodyPanel.add(cardsGrid, BorderLayout.NORTH);

        // Subject Difference Table Card
        CardPanel tableCard = new CardPanel(12);
        tableCard.setLayout(new BorderLayout(8, 8));

        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);
        JLabel tableTitle = new JLabel("Subject-by-Subject Score Comparison");
        tableTitle.setFont(UITheme.FONT_SUBTITLE);
        tableTitle.setForeground(UITheme.TEXT_MAIN);

        lblOutcome = new JLabel("Select two students above to inspect comparative metrics.");
        lblOutcome.setFont(UITheme.FONT_BOLD);
        lblOutcome.setForeground(UITheme.PRIMARY_BLUE);

        tableHeader.add(tableTitle, BorderLayout.WEST);
        tableHeader.add(lblOutcome, BorderLayout.EAST);
        tableCard.add(tableHeader, BorderLayout.NORTH);

        String[] cols = {"Course Code", "Subject Name", "Max Marks", "Student A Score", "Student B Score", "Difference (A - B)", "Leading Student"};
        diffTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        diffTable = new ModernTable(diffTableModel);
        tableCard.add(diffTable.createScrollPane(), BorderLayout.CENTER);

        bodyPanel.add(tableCard, BorderLayout.CENTER);

        centerPanel.add(bodyPanel, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
    }

    private CardPanel createStudentCard(String headerTitle, boolean isA) {
        CardPanel card = new CardPanel(12);
        card.setLayout(new BorderLayout(8, 8));

        JLabel title = new JLabel(headerTitle);
        title.setFont(UITheme.FONT_SUBTITLE);
        title.setForeground(isA ? UITheme.PRIMARY_BLUE : UITheme.PURPLE_ACCENT);
        card.add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(7, 2, 6, 6));
        grid.setOpaque(false);

        if (isA) {
            lblNameA = new JLabel("-");
            lblRollA = new JLabel("-");
            lblSecA = new JLabel("-");
            lblTotalA = new JLabel("-");
            lblPercentA = new JLabel("-");
            lblGradeA = new JLabel("-");
            lblRankA = new JLabel("-");

            grid.add(createPropLabel("Name:")); grid.add(lblNameA);
            grid.add(createPropLabel("Roll No:")); grid.add(lblRollA);
            grid.add(createPropLabel("Section:")); grid.add(lblSecA);
            grid.add(createPropLabel("Total Marks:")); grid.add(lblTotalA);
            grid.add(createPropLabel("Percentage:")); grid.add(lblPercentA);
            grid.add(createPropLabel("Letter Grade:")); grid.add(lblGradeA);
            grid.add(createPropLabel("Class Rank:")); grid.add(lblRankA);
        } else {
            lblNameB = new JLabel("-");
            lblRollB = new JLabel("-");
            lblSecB = new JLabel("-");
            lblTotalB = new JLabel("-");
            lblPercentB = new JLabel("-");
            lblGradeB = new JLabel("-");
            lblRankB = new JLabel("-");

            grid.add(createPropLabel("Name:")); grid.add(lblNameB);
            grid.add(createPropLabel("Roll No:")); grid.add(lblRollB);
            grid.add(createPropLabel("Section:")); grid.add(lblSecB);
            grid.add(createPropLabel("Total Marks:")); grid.add(lblTotalB);
            grid.add(createPropLabel("Percentage:")); grid.add(lblPercentB);
            grid.add(createPropLabel("Letter Grade:")); grid.add(lblGradeB);
            grid.add(createPropLabel("Class Rank:")); grid.add(lblRankB);
        }

        card.add(grid, BorderLayout.CENTER);
        return card;
    }

    private JLabel createPropLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.FONT_BOLD);
        l.setForeground(UITheme.TEXT_MUTED);
        return l;
    }

    public void refreshDropdowns() {
        cmbStudentA.removeAllItems();
        cmbStudentB.removeAllItems();
        List<Student> students = studentService.getAllStudents();
        for (Student s : students) {
            cmbStudentA.addItem(new StudentItem(s));
            cmbStudentB.addItem(new StudentItem(s));
        }
        if (students.size() > 1) {
            cmbStudentB.setSelectedIndex(1);
        }
        performComparison();
    }

    private void performComparison() {
        StudentItem itemA = (StudentItem) cmbStudentA.getSelectedItem();
        StudentItem itemB = (StudentItem) cmbStudentB.getSelectedItem();
        if (itemA == null || itemB == null) return;

        // Ensure rankings are calculated
        List<StudentPerformance> ranked = analyticsService.calculateAllPerformances();

        StudentPerformance pA = ranked.stream()
                .filter(p -> p.getStudent().getStudentId() == itemA.student.getStudentId())
                .findFirst()
                .orElse(null);

        StudentPerformance pB = ranked.stream()
                .filter(p -> p.getStudent().getStudentId() == itemB.student.getStudentId())
                .findFirst()
                .orElse(null);

        if (pA == null || pB == null) return;

        // Fill A
        lblNameA.setText(pA.getStudent().getName());
        lblRollA.setText(pA.getStudent().getRollNumber());
        lblSecA.setText(pA.getStudent().getSection());
        lblTotalA.setText(String.format("%.1f / %.1f", pA.getTotalObtainedMarks(), pA.getTotalMaxMarks()));
        lblPercentA.setText(String.format("%.2f%%", pA.getPercentage()));
        lblGradeA.setText(pA.getGrade() + " (GPA: " + pA.getGpa() + ")");
        lblRankA.setText("#" + pA.getRank());

        // Fill B
        lblNameB.setText(pB.getStudent().getName());
        lblRollB.setText(pB.getStudent().getRollNumber());
        lblSecB.setText(pB.getStudent().getSection());
        lblTotalB.setText(String.format("%.1f / %.1f", pB.getTotalObtainedMarks(), pB.getTotalMaxMarks()));
        lblPercentB.setText(String.format("%.2f%%", pB.getPercentage()));
        lblGradeB.setText(pB.getGrade() + " (GPA: " + pB.getGpa() + ")");
        lblRankB.setText("#" + pB.getRank());

        double diff = pA.getPercentage() - pB.getPercentage();
        if (Math.abs(diff) < 0.001) {
            lblOutcome.setText("Students are tied at " + String.format("%.2f%%", pA.getPercentage()));
        } else if (diff > 0) {
            lblOutcome.setText(String.format("▲ %s leads by +%.2f%%", pA.getStudent().getName(), diff));
        } else {
            lblOutcome.setText(String.format("▲ %s leads by +%.2f%%", pB.getStudent().getName(), -diff));
        }

        // Fill Difference Table
        diffTableModel.setRowCount(0);
        List<Subject> subjects = subjectService.getAllSubjects();
        for (Subject sub : subjects) {
            Mark mA = pA.getMarksMap().get(sub);
            Mark mB = pB.getMarksMap().get(sub);

            String scoreAStr = (mA != null && mA.hasNumericScore()) ? String.valueOf(mA.getScore()) : (mA != null && mA.isAbsent() ? "ABSENT" : "-");
            String scoreBStr = (mB != null && mB.hasNumericScore()) ? String.valueOf(mB.getScore()) : (mB != null && mB.isAbsent() ? "ABSENT" : "-");

            String diffStr = "-";
            String leader = "TIED";
            if (mA != null && mA.hasNumericScore() && mB != null && mB.hasNumericScore()) {
                double subDiff = mA.getScore() - mB.getScore();
                diffStr = String.format("%+.1f", subDiff);
                if (subDiff > 0) leader = pA.getStudent().getName();
                else if (subDiff < 0) leader = pB.getStudent().getName();
            }

            diffTableModel.addRow(new Object[]{
                    sub.getCode(),
                    sub.getName(),
                    sub.getMaxMarks(),
                    scoreAStr,
                    scoreBStr,
                    diffStr,
                    leader
            });
        }
    }
}
