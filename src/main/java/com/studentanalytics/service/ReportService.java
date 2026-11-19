package com.studentanalytics.service;

import com.studentanalytics.concurrency.ReportWorkerThreadPool;
import com.studentanalytics.model.*;
import com.studentanalytics.report.CsvExporter;
import com.studentanalytics.report.ReportGenerator;

import javax.swing.SwingUtilities;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.Future;
import java.util.function.Consumer;

/**
 * Service managing asynchronous and synchronous report generation.
 * Demonstrates:
 * - Multithreading: ExecutorService background submission via ReportWorkerThreadPool.
 * - Swing concurrency rule: Marshaling background thread completion callbacks
 *   back onto the Event Dispatch Thread (EDT) using SwingUtilities.invokeLater.
 */
public class ReportService {

    private final AnalyticsService analyticsService;
    private final SubjectService subjectService;
    private final ReportWorkerThreadPool threadPool;

    public ReportService(AnalyticsService analyticsService, SubjectService subjectService) {
        this.analyticsService = analyticsService;
        this.subjectService = subjectService;
        this.threadPool = ReportWorkerThreadPool.getInstance();
    }

    public String generateIndividualReport(Student student) {
        StudentPerformance perf = analyticsService.calculateStudentPerformance(student);
        List<Subject> subjects = subjectService.getAllSubjects();
        return ReportGenerator.generateIndividualStudentReport(perf, subjects);
    }

    public String generateClassReport() {
        ClassAnalyticsSummary summary = analyticsService.generateClassSummary();
        List<Subject> subjects = subjectService.getAllSubjects();
        return ReportGenerator.generateClassPerformanceReport(summary, subjects);
    }

    public String generateSubjectStatisticsReport() {
        ClassAnalyticsSummary summary = analyticsService.generateClassSummary();
        return ReportGenerator.generateSubjectStatisticsReport(summary.getSubjectStatisticsMap());
    }

    public String generateRankingReport() {
        List<StudentPerformance> ranked = analyticsService.calculateAllPerformances();
        return ReportGenerator.generateStudentRankingReport(ranked);
    }

    /**
     * Asynchronously generates an individual report in the background, delivering
     * results safely on the Swing EDT.
     */
    public Future<?> generateIndividualReportAsync(Student student, Consumer<String> onSuccess, Consumer<Throwable> onError) {
        return threadPool.submit(() -> {
            try {
                String report = generateIndividualReport(student);
                SwingUtilities.invokeLater(() -> onSuccess.accept(report));
            } catch (Throwable t) {
                SwingUtilities.invokeLater(() -> onError.accept(t));
            }
        });
    }

    /**
     * Asynchronously generates a complete class report on a background worker thread.
     */
    public Future<?> generateClassReportAsync(Consumer<String> onSuccess, Consumer<Throwable> onError) {
        return threadPool.submit(() -> {
            try {
                String report = generateClassReport();
                SwingUtilities.invokeLater(() -> onSuccess.accept(report));
            } catch (Throwable t) {
                SwingUtilities.invokeLater(() -> onError.accept(t));
            }
        });
    }

    /**
     * Asynchronously exports class performance to CSV.
     */
    public Future<?> exportPerformanceCsvAsync(File file, Runnable onSuccess, Consumer<Throwable> onError) {
        return threadPool.submit(() -> {
            try {
                List<StudentPerformance> performances = analyticsService.calculateAllPerformances();
                List<Subject> subjects = subjectService.getAllSubjects();
                CsvExporter.exportPerformanceReportToCsv(performances, subjects, file);
                SwingUtilities.invokeLater(onSuccess);
            } catch (IOException | RuntimeException t) {
                SwingUtilities.invokeLater(() -> onError.accept(t));
            }
        });
    }
}
