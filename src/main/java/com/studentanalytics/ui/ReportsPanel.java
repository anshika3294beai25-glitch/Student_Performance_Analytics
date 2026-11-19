package com.studentanalytics.ui;

import com.studentanalytics.model.Student;
import com.studentanalytics.service.ReportService;
import com.studentanalytics.service.StudentService;
import com.studentanalytics.ui.components.CardPanel;
import com.studentanalytics.ui.components.ModernButton;
import com.studentanalytics.ui.components.UITheme;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Report Generation and Export panel.
 * Demonstrates:
 * - Asynchronous background processing via ExecutorService.
 * - Non-blocking UI while calculating reports.
 * - Monospaced formatted preview and file export.
 */
public class ReportsPanel extends JPanel {

    private final ReportService reportService;
    private final StudentService studentService;

    private JComboBox<StudentReportItem> cmbStudents;
    private JTextArea txtReportPreview;
    private JProgressBar progressBar;
    private JLabel lblStatus;

    private static class StudentReportItem {
        final Student student;
        StudentReportItem(Student s) { this.student = s; }
        @Override public String toString() { return student.getRollNumber() + " - " + student.getName(); }
    }

    public ReportsPanel(ReportService reportService, StudentService studentService) {
        this.reportService = reportService;
        this.studentService = studentService;

        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        initUI();
        refreshStudents();
    }

    private void initUI() {
        // --- Header ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("Academic Report Generation Center");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_MAIN);

        JLabel subtitle = new JLabel("Generate, preview, print, and export individual student cards, class summaries, and rankings.");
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

        // Top Toolbar Card
        CardPanel toolCard = new CardPanel(12);
        toolCard.setLayout(new BorderLayout(8, 8));

        JPanel buttonsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        buttonsRow.setOpaque(false);

        JLabel selLbl = new JLabel("Student:");
        selLbl.setFont(UITheme.FONT_BOLD);
        cmbStudents = new JComboBox<>();

        ModernButton btnIndivReport = new ModernButton("Generate Student Report Card", ModernButton.ButtonType.PRIMARY);
        btnIndivReport.addActionListener(e -> generateIndividualReport());

        ModernButton btnClassReport = new ModernButton("Complete Class Report", ModernButton.ButtonType.SECONDARY);
        btnClassReport.addActionListener(e -> generateClassReport());

        ModernButton btnSubjectStats = new ModernButton("Subject Statistics Report", ModernButton.ButtonType.SECONDARY);
        btnSubjectStats.addActionListener(e -> generateSubjectStatsReport());

        ModernButton btnRankingsReport = new ModernButton("Student Ranking Report", ModernButton.ButtonType.SECONDARY);
        btnRankingsReport.addActionListener(e -> generateRankingReport());

        buttonsRow.add(selLbl);
        buttonsRow.add(cmbStudents);
        buttonsRow.add(btnIndivReport);
        buttonsRow.add(btnClassReport);
        buttonsRow.add(btnSubjectStats);
        buttonsRow.add(btnRankingsReport);

        toolCard.add(buttonsRow, BorderLayout.CENTER);

        // Progress row
        JPanel progressRow = new JPanel(new BorderLayout(8, 4));
        progressRow.setOpaque(false);
        progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setVisible(false);
        progressBar.setPreferredSize(new Dimension(160, 16));

        lblStatus = new JLabel("Ready to generate reports.");
        lblStatus.setFont(UITheme.FONT_SMALL);
        lblStatus.setForeground(UITheme.TEXT_MUTED);

        progressRow.add(lblStatus, BorderLayout.WEST);
        progressRow.add(progressBar, BorderLayout.EAST);
        toolCard.add(progressRow, BorderLayout.SOUTH);

        centerPanel.add(toolCard, BorderLayout.NORTH);

        // Report Preview Card
        CardPanel previewCard = new CardPanel(12);
        previewCard.setLayout(new BorderLayout(8, 8));

        JPanel previewHeader = new JPanel(new BorderLayout());
        previewHeader.setOpaque(false);
        JLabel previewTitle = new JLabel("Report Document Preview (Monospace Formatted)");
        previewTitle.setFont(UITheme.FONT_SUBTITLE);
        previewTitle.setForeground(UITheme.TEXT_MAIN);

        JPanel exportBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        exportBtns.setOpaque(false);

        ModernButton btnSaveText = new ModernButton("Save Report (.txt)", ModernButton.ButtonType.SECONDARY);
        btnSaveText.addActionListener(e -> handleSaveReportText());

        ModernButton btnPrint = new ModernButton("Print / Print Preview", ModernButton.ButtonType.SECONDARY);
        btnPrint.addActionListener(e -> handlePrint());

        exportBtns.add(btnSaveText);
        exportBtns.add(btnPrint);

        previewHeader.add(previewTitle, BorderLayout.WEST);
        previewHeader.add(exportBtns, BorderLayout.EAST);
        previewCard.add(previewHeader, BorderLayout.NORTH);

        txtReportPreview = new JTextArea();
        txtReportPreview.setFont(UITheme.FONT_MONO);
        txtReportPreview.setEditable(false);
        txtReportPreview.setBackground(new Color(250, 250, 250));
        txtReportPreview.setForeground(UITheme.TEXT_MAIN);
        txtReportPreview.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        txtReportPreview.setText("Select a report action above to generate and inspect academic analytics.");

        JScrollPane textScroll = new JScrollPane(txtReportPreview);
        textScroll.setBorder(BorderFactory.createLineBorder(UITheme.CARD_BORDER, 1));
        previewCard.add(textScroll, BorderLayout.CENTER);

        centerPanel.add(previewCard, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
    }

    public void refreshStudents() {
        cmbStudents.removeAllItems();
        List<Student> students = studentService.getAllStudents();
        for (Student s : students) {
            cmbStudents.addItem(new StudentReportItem(s));
        }
    }

    private void generateIndividualReport() {
        StudentReportItem item = (StudentReportItem) cmbStudents.getSelectedItem();
        if (item == null) {
            JOptionPane.showMessageDialog(this, "Please select a student.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setBusy(true, "Generating individual performance report for " + item.student.getName() + " on background worker thread...");
        reportService.generateIndividualReportAsync(item.student,
                reportText -> {
                    txtReportPreview.setText(reportText);
                    txtReportPreview.setCaretPosition(0);
                    setBusy(false, "Individual report generated successfully.");
                },
                error -> {
                    setBusy(false, "Error: " + error.getMessage());
                    JOptionPane.showMessageDialog(this, "Failed to generate report: " + error.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
        );
    }

    private void generateClassReport() {
        setBusy(true, "Calculating full class metrics and rendering comprehensive report...");
        reportService.generateClassReportAsync(
                reportText -> {
                    txtReportPreview.setText(reportText);
                    txtReportPreview.setCaretPosition(0);
                    setBusy(false, "Class performance report generated successfully.");
                },
                error -> {
                    setBusy(false, "Error: " + error.getMessage());
                    JOptionPane.showMessageDialog(this, "Failed to generate class report: " + error.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
        );
    }

    private void generateSubjectStatsReport() {
        setBusy(true, "Computing subject variances, averages, and standard deviations...");
        reportService.generateClassReportAsync(
                res -> {
                    String report = reportService.generateSubjectStatisticsReport();
                    txtReportPreview.setText(report);
                    txtReportPreview.setCaretPosition(0);
                    setBusy(false, "Subject statistics generated successfully.");
                },
                error -> setBusy(false, "Error: " + error.getMessage())
        );
    }

    private void generateRankingReport() {
        setBusy(true, "Executing Comparator sorting and deterministic ranking algorithm...");
        reportService.generateClassReportAsync(
                res -> {
                    String report = reportService.generateRankingReport();
                    txtReportPreview.setText(report);
                    txtReportPreview.setCaretPosition(0);
                    setBusy(false, "Student rankings generated successfully.");
                },
                error -> setBusy(false, "Error: " + error.getMessage())
        );
    }

    private void handleSaveReportText() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("Academic_Report.txt"));
        int res = chooser.showSaveDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            try (FileWriter fw = new FileWriter(f, StandardCharsets.UTF_8)) {
                fw.write(txtReportPreview.getText());
                JOptionPane.showMessageDialog(this, "Report saved to:\n" + f.getAbsolutePath(), "Saved", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Save error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handlePrint() {
        try {
            boolean complete = txtReportPreview.print();
            if (complete) {
                JOptionPane.showMessageDialog(this, "Printing completed successfully.", "Print", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Printing error: " + ex.getMessage(), "Print Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setBusy(boolean busy, String statusMessage) {
        progressBar.setVisible(busy);
        lblStatus.setText(statusMessage);
    }
}
