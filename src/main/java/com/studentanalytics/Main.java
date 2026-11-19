package com.studentanalytics;

import com.studentanalytics.database.DatabaseManager;
import com.studentanalytics.demo.SampleDataGenerator;
import com.studentanalytics.service.AnalyticsService;
import com.studentanalytics.service.MarksService;
import com.studentanalytics.service.ReportService;
import com.studentanalytics.service.StudentService;
import com.studentanalytics.service.SubjectService;
import com.studentanalytics.ui.MainFrame;

import javax.swing.*;
import java.awt.GraphicsEnvironment;

/**
 * Application Entry Point.
 * Course: Programming in Java (25CSE0202)
 * B.E. CSE (AI & ML) - Chitkara University
 *
 * Demonstrates:
 * - Application bootstrapping, JDBC initialization, Event Dispatch Thread scheduling.
 * - Headless fallback detection for automated test and CI environments.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("====================================================================");
        System.out.println("  STUDENT PERFORMANCE ANALYTICS TOOL (v1.0.0)");
        System.out.println("  Course: Programming in Java (25CSE0202) - B.E. CSE (AI & ML)");
        System.out.println("  Chitkara University Institute of Engineering and Technology");
        System.out.println("====================================================================");

        // 1. Initialize Database & Schema
        try {
            DatabaseManager dbManager = DatabaseManager.getInstance();
            System.out.println("Active Database Mode: " + dbManager.getConfig().getCurrentMode().getDisplayName());
            System.out.println("Database URL: " + dbManager.getConfig().getUrl());
        } catch (Exception ex) {
            System.err.println("Fatal: Could not initialize database: " + ex.getMessage());
            ex.printStackTrace();
            System.exit(1);
        }

        // 2. Headless Check (Supports CI/CD, headless terminals, and Docker)
        boolean isHeadless = GraphicsEnvironment.isHeadless();
        for (String arg : args) {
            if ("--headless".equalsIgnoreCase(arg) || "--cli".equalsIgnoreCase(arg)) {
                isHeadless = true;
                break;
            }
        }

        if (isHeadless) {
            runHeadlessCliReport();
            return;
        }

        // 3. Launch GUI on Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            try {
                // Set system look and feel for native typography and controls
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception e) {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ignored) {}
            }

            try {
                MainFrame frame = new MainFrame();
                frame.setVisible(true);
                System.out.println("Swing Desktop User Interface launched successfully on EDT.");
            } catch (Exception e) {
                System.err.println("Failed to launch GUI: " + e.getMessage());
                e.printStackTrace();
                System.out.println("Falling back to CLI Report mode...");
                runHeadlessCliReport();
            }
        });
    }

    private static void runHeadlessCliReport() {
        System.out.println("\n[HEADLESS MODE DETECTED] Generating Class Academic Report to Console...\n");
        StudentService studentService = new StudentService();
        SubjectService subjectService = new SubjectService();
        MarksService marksService = new MarksService(studentService, subjectService);
        AnalyticsService analyticsService = new AnalyticsService(studentService, subjectService, marksService);
        ReportService reportService = new ReportService(analyticsService, subjectService);
        SampleDataGenerator generator = new SampleDataGenerator(studentService, subjectService, marksService);

        generator.seedDemoDataIfEmpty();

        String report = reportService.generateClassReport();
        System.out.println(report);
        System.out.println("\nHeadless execution completed successfully.");
    }
}
