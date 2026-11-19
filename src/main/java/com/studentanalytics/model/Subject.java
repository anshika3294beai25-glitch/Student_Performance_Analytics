package com.studentanalytics.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Model class representing an academic subject.
 * Demonstrates:
 * - OOP: Encapsulation, Validation in setters/constructors, Comparable implementation.
 * - Implements natural code-based sorting.
 */
public class Subject implements Comparable<Subject>, Serializable {

    private static final long serialVersionUID = 1L;

    private int subjectId;
    private String code;
    private String name;
    private double maxMarks;
    private double passingMarks;
    private int credits;

    public Subject() {
        this.maxMarks = 100.0;
        this.passingMarks = 40.0;
        this.credits = 4;
    }

    public Subject(String code, String name, double maxMarks, double passingMarks, int credits) {
        this(0, code, name, maxMarks, passingMarks, credits);
    }

    public Subject(int subjectId, String code, String name, double maxMarks, double passingMarks, int credits) {
        this.subjectId = subjectId;
        this.code = code != null ? code.trim().toUpperCase() : "";
        this.name = name != null ? name.trim() : "";
        setMaxMarks(maxMarks);
        setPassingMarks(passingMarks);
        this.credits = credits > 0 ? credits : 4;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code != null ? code.trim().toUpperCase() : "";
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name != null ? name.trim() : "";
    }

    public double getMaxMarks() {
        return maxMarks;
    }

    public final void setMaxMarks(double maxMarks) {
        if (maxMarks <= 0) {
            throw new IllegalArgumentException("Maximum marks must be strictly positive (> 0). Provided: " + maxMarks);
        }
        this.maxMarks = maxMarks;
    }

    public double getPassingMarks() {
        return passingMarks;
    }

    public final void setPassingMarks(double passingMarks) {
        if (passingMarks < 0) {
            throw new IllegalArgumentException("Passing marks cannot be negative. Provided: " + passingMarks);
        }
        if (this.maxMarks > 0 && passingMarks > this.maxMarks) {
            throw new IllegalArgumentException("Passing marks cannot exceed maximum marks (" + this.maxMarks + "). Provided: " + passingMarks);
        }
        this.passingMarks = passingMarks;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        if (credits <= 0) {
            throw new IllegalArgumentException("Credits must be greater than zero. Provided: " + credits);
        }
        this.credits = credits;
    }

    @Override
    public int compareTo(Subject other) {
        if (other == null) return 1;
        if (this.code == null && other.code == null) return 0;
        if (this.code == null) return -1;
        return this.code.compareToIgnoreCase(other.code);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Subject subject = (Subject) o;
        if (code != null && !code.isEmpty()) {
            return code.equalsIgnoreCase(subject.code);
        }
        return subjectId == subject.subjectId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(code != null ? code.toUpperCase() : subjectId);
    }

    @Override
    public String toString() {
        return String.format("%s - %s (Max: %.1f)", code, name, maxMarks);
    }
}
