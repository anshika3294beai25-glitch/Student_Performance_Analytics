package com.studentanalytics.model;

import java.io.Serializable;

/**
 * Model class encapsulating statistical aggregates for a specific subject.
 * Demonstrates:
 * - Statistical computations (mean, min, max, pass rate, standard deviation).
 * - Encapsulation.
 */
public class SubjectStatistics implements Serializable {

    private static final long serialVersionUID = 1L;

    private Subject subject;
    private int totalEnrolled;
    private int totalAppeared;
    private int totalAbsent;
    private int totalMissing;
    private double averageMarks;
    private double highestScore;
    private double lowestScore;
    private int passedCount;
    private int failedCount;
    private double passRatePercentage;
    private double standardDeviation;

    public SubjectStatistics(Subject subject) {
        this.subject = subject;
        this.highestScore = 0.0;
        this.lowestScore = 0.0;
    }

    public Subject getSubject() {
        return subject;
    }

    public void setSubject(Subject subject) {
        this.subject = subject;
    }

    public int getTotalEnrolled() {
        return totalEnrolled;
    }

    public void setTotalEnrolled(int totalEnrolled) {
        this.totalEnrolled = totalEnrolled;
    }

    public int getTotalAppeared() {
        return totalAppeared;
    }

    public void setTotalAppeared(int totalAppeared) {
        this.totalAppeared = totalAppeared;
    }

    public int getTotalAbsent() {
        return totalAbsent;
    }

    public void setTotalAbsent(int totalAbsent) {
        this.totalAbsent = totalAbsent;
    }

    public int getTotalMissing() {
        return totalMissing;
    }

    public void setTotalMissing(int totalMissing) {
        this.totalMissing = totalMissing;
    }

    public double getAverageMarks() {
        return averageMarks;
    }

    public void setAverageMarks(double averageMarks) {
        this.averageMarks = averageMarks;
    }

    public double getHighestScore() {
        return highestScore;
    }

    public void setHighestScore(double highestScore) {
        this.highestScore = highestScore;
    }

    public double getLowestScore() {
        return lowestScore;
    }

    public void setLowestScore(double lowestScore) {
        this.lowestScore = lowestScore;
    }

    public int getPassedCount() {
        return passedCount;
    }

    public void setPassedCount(int passedCount) {
        this.passedCount = passedCount;
    }

    public int getFailedCount() {
        return failedCount;
    }

    public void setFailedCount(int failedCount) {
        this.failedCount = failedCount;
    }

    public double getPassRatePercentage() {
        return passRatePercentage;
    }

    public void setPassRatePercentage(double passRatePercentage) {
        this.passRatePercentage = passRatePercentage;
    }

    public double getStandardDeviation() {
        return standardDeviation;
    }

    public void setStandardDeviation(double standardDeviation) {
        this.standardDeviation = standardDeviation;
    }

    public double getAveragePercentage() {
        if (subject != null && subject.getMaxMarks() > 0) {
            return (averageMarks / subject.getMaxMarks()) * 100.0;
        }
        return 0.0;
    }

    @Override
    public String toString() {
        return String.format("SubjectStatistics[%s: Avg=%.2f, Max=%.1f, Min=%.1f, PassRate=%.1f%%]",
                subject != null ? subject.getCode() : "N/A", averageMarks, highestScore, lowestScore, passRatePercentage);
    }
}
