package com.studentanalytics.model;

import java.io.Serializable;
import java.util.*;

/**
 * Encapsulates full-class academic performance aggregates and metrics.
 * Demonstrates:
 * - Aggregation of complex analytical results.
 * - Integration with Stream API Collector results.
 */
public class ClassAnalyticsSummary implements Serializable {

    private static final long serialVersionUID = 1L;

    private int totalStudents;
    private int totalSubjects;
    private double classAveragePercentage;
    private double highestPercentage;
    private double lowestPercentage;
    private double classPassRate;
    private int totalPassed;
    private int totalFailed;

    // Grade distribution map: Grade label -> Count of students
    private final Map<String, Long> gradeDistribution = new LinkedHashMap<>();

    // Section-wise average percentage: Section -> Average percentage
    private final Map<String, Double> sectionAverages = new TreeMap<>();

    // Subject statistics: Subject -> SubjectStatistics
    private final Map<Subject, SubjectStatistics> subjectStatisticsMap = new LinkedHashMap<>();

    // Leaderboard list
    private List<StudentPerformance> rankedStudents = new ArrayList<>();

    public ClassAnalyticsSummary() {
    }

    public int getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(int totalStudents) {
        this.totalStudents = totalStudents;
    }

    public int getTotalSubjects() {
        return totalSubjects;
    }

    public void setTotalSubjects(int totalSubjects) {
        this.totalSubjects = totalSubjects;
    }

    public double getClassAveragePercentage() {
        return classAveragePercentage;
    }

    public void setClassAveragePercentage(double classAveragePercentage) {
        this.classAveragePercentage = classAveragePercentage;
    }

    public double getHighestPercentage() {
        return highestPercentage;
    }

    public void setHighestPercentage(double highestPercentage) {
        this.highestPercentage = highestPercentage;
    }

    public double getLowestPercentage() {
        return lowestPercentage;
    }

    public void setLowestPercentage(double lowestPercentage) {
        this.lowestPercentage = lowestPercentage;
    }

    public double getClassPassRate() {
        return classPassRate;
    }

    public void setClassPassRate(double classPassRate) {
        this.classPassRate = classPassRate;
    }

    public int getTotalPassed() {
        return totalPassed;
    }

    public void setTotalPassed(int totalPassed) {
        this.totalPassed = totalPassed;
    }

    public int getTotalFailed() {
        return totalFailed;
    }

    public void setTotalFailed(int totalFailed) {
        this.totalFailed = totalFailed;
    }

    public Map<String, Long> getGradeDistribution() {
        return Collections.unmodifiableMap(gradeDistribution);
    }

    public void setGradeDistribution(Map<String, Long> distribution) {
        this.gradeDistribution.clear();
        if (distribution != null) {
            this.gradeDistribution.putAll(distribution);
        }
    }

    public Map<String, Double> getSectionAverages() {
        return Collections.unmodifiableMap(sectionAverages);
    }

    public void setSectionAverages(Map<String, Double> averages) {
        this.sectionAverages.clear();
        if (averages != null) {
            this.sectionAverages.putAll(averages);
        }
    }

    public Map<Subject, SubjectStatistics> getSubjectStatisticsMap() {
        return Collections.unmodifiableMap(subjectStatisticsMap);
    }

    public void setSubjectStatisticsMap(Map<Subject, SubjectStatistics> stats) {
        this.subjectStatisticsMap.clear();
        if (stats != null) {
            this.subjectStatisticsMap.putAll(stats);
        }
    }

    public List<StudentPerformance> getRankedStudents() {
        return Collections.unmodifiableList(rankedStudents);
    }

    public void setRankedStudents(List<StudentPerformance> rankedStudents) {
        this.rankedStudents = rankedStudents != null ? new ArrayList<>(rankedStudents) : new ArrayList<>();
    }

    public List<StudentPerformance> getTopFiveStudents() {
        if (rankedStudents == null || rankedStudents.isEmpty()) {
            return Collections.emptyList();
        }
        return rankedStudents.stream()
                .limit(5)
                .toList();
    }
}
