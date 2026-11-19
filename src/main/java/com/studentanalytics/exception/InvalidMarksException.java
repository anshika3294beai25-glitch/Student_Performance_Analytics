package com.studentanalytics.exception;

/**
 * Checked exception thrown when an invalid mark value is entered (e.g. negative,
 * exceeding subject maximum marks, or assigning non-positive maximum marks).
 * Demonstrates:
 * - Domain validation with custom checked exceptions.
 */
public class InvalidMarksException extends StudentAnalyticsException {

    private static final long serialVersionUID = 1L;

    private final Double score;
    private final Double maxMarks;

    public InvalidMarksException(String message) {
        super(message);
        this.score = null;
        this.maxMarks = null;
    }

    public InvalidMarksException(Double score, Double maxMarks, String message) {
        super(message);
        this.score = score;
        this.maxMarks = maxMarks;
    }

    public Double getScore() {
        return score;
    }

    public Double getMaxMarks() {
        return maxMarks;
    }
}
