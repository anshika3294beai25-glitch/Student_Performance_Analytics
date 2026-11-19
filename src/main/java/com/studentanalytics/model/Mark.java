package com.studentanalytics.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Model class representing a mark/score obtained by a student in a specific subject.
 * Demonstrates:
 * - OOP: Encapsulation, State Validation, Immutability/Mutability design.
 * - Missing/Absent mark handling (avoiding silent zero conversion).
 */
public class Mark implements Serializable {

    private static final long serialVersionUID = 1L;

    private int markId;
    private int studentId;
    private int subjectId;
    private Double score;      // null when not yet entered or absent
    private boolean absent;    // explicitly marks absent vs pending
    private String remarks;

    public Mark() {
        this.score = null;
        this.absent = false;
        this.remarks = "";
    }

    public Mark(int studentId, int subjectId, Double score, boolean absent, String remarks) {
        this(0, studentId, subjectId, score, absent, remarks);
    }

    public Mark(int markId, int studentId, int subjectId, Double score, boolean absent, String remarks) {
        this.markId = markId;
        this.studentId = studentId;
        this.subjectId = subjectId;
        this.absent = absent;
        this.score = absent ? null : score;
        this.remarks = remarks != null ? remarks.trim() : "";
    }

    public int getMarkId() {
        return markId;
    }

    public void setMarkId(int markId) {
        this.markId = markId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        if (score != null && score < 0) {
            throw new IllegalArgumentException("Score cannot be negative. Provided: " + score);
        }
        this.score = score;
        if (score != null) {
            this.absent = false;
        }
    }

    public boolean isAbsent() {
        return absent;
    }

    public void setAbsent(boolean absent) {
        this.absent = absent;
        if (absent) {
            this.score = null;
        }
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks != null ? remarks.trim() : "";
    }

    /**
     * Checks if this record has no recorded score (neither graded nor explicitly absent).
     */
    public boolean isMissing() {
        return !absent && score == null;
    }

    /**
     * Checks whether an actual numerical score exists.
     */
    public boolean hasNumericScore() {
        return !absent && score != null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Mark mark = (Mark) o;
        if (markId != 0 && mark.markId != 0) {
            return markId == mark.markId;
        }
        return studentId == mark.studentId && subjectId == mark.subjectId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(markId != 0 ? markId : Objects.hash(studentId, subjectId));
    }

    @Override
    public String toString() {
        if (absent) {
            return String.format("Mark[student=%d, subject=%d, ABSENT]", studentId, subjectId);
        }
        return String.format("Mark[student=%d, subject=%d, score=%s]",
                studentId, subjectId, score != null ? String.valueOf(score) : "N/A");
    }
}
