package com.studentanalytics.model;

import java.io.Serializable;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Calculated aggregate model representing a student's comprehensive academic performance.
 * Demonstrates:
 * - OOP: Aggregation, Encapsulation, State Derivation.
 * - Collections: Map (LinkedHashMap) preservation of subject order.
 */
public class StudentPerformance implements Serializable {

    private static final long serialVersionUID = 1L;

    private Student student;
    private final Map<Subject, Mark> marksMap = new LinkedHashMap<>();
    private double totalObtainedMarks;
    private double totalMaxMarks;
    private double percentage;
    private String grade;
    private double gpa;
    private boolean passed;
    private int rank;
    private Subject highestSubject;
    private double highestScore;
    private Subject lowestSubject;
    private double lowestScore;
    private int missingMarksCount;
    private int absentCount;

    public StudentPerformance(Student student) {
        this.student = student;
        this.grade = "N/A";
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public Map<Subject, Mark> getMarksMap() {
        return Collections.unmodifiableMap(marksMap);
    }

    public void addMark(Subject subject, Mark mark) {
        if (subject != null) {
            marksMap.put(subject, mark);
        }
    }

    public void setMarks(Map<Subject, Mark> marks) {
        this.marksMap.clear();
        if (marks != null) {
            this.marksMap.putAll(marks);
        }
    }

    public double getTotalObtainedMarks() {
        return totalObtainedMarks;
    }

    public void setTotalObtainedMarks(double totalObtainedMarks) {
        this.totalObtainedMarks = totalObtainedMarks;
    }

    public double getTotalMaxMarks() {
        return totalMaxMarks;
    }

    public void setTotalMaxMarks(double totalMaxMarks) {
        this.totalMaxMarks = totalMaxMarks;
    }

    public double getPercentage() {
        return percentage;
    }

    public void setPercentage(double percentage) {
        this.percentage = percentage;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade != null ? grade : "N/A";
    }

    public double getGpa() {
        return gpa;
    }

    public void setGpa(double gpa) {
        this.gpa = gpa;
    }

    public boolean isPassed() {
        return passed;
    }

    public void setPassed(boolean passed) {
        this.passed = passed;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    public Subject getHighestSubject() {
        return highestSubject;
    }

    public void setHighestSubject(Subject highestSubject) {
        this.highestSubject = highestSubject;
    }

    public double getHighestScore() {
        return highestScore;
    }

    public void setHighestScore(double highestScore) {
        this.highestScore = highestScore;
    }

    public Subject getLowestSubject() {
        return lowestSubject;
    }

    public void setLowestSubject(Subject lowestSubject) {
        this.lowestSubject = lowestSubject;
    }

    public double getLowestScore() {
        return lowestScore;
    }

    public void setLowestScore(double lowestScore) {
        this.lowestScore = lowestScore;
    }

    public int getMissingMarksCount() {
        return missingMarksCount;
    }

    public void setMissingMarksCount(int missingMarksCount) {
        this.missingMarksCount = missingMarksCount;
    }

    public int getAbsentCount() {
        return absentCount;
    }

    public void setAbsentCount(int absentCount) {
        this.absentCount = absentCount;
    }

    public Double getSubjectScore(Subject subject) {
        Mark mark = marksMap.get(subject);
        return (mark != null && mark.hasNumericScore()) ? mark.getScore() : null;
    }

    @Override
    public String toString() {
        return String.format("Performance[%s | Total: %.1f/%.1f (%.2f%%) | Grade: %s | Rank: %d]",
                student.getName(), totalObtainedMarks, totalMaxMarks, percentage, grade, rank);
    }
}
