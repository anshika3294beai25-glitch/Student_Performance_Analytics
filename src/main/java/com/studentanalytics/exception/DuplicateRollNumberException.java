package com.studentanalytics.exception;

/**
 * Checked exception thrown when an attempt is made to insert or update a student
 * with an already existing roll number.
 * Demonstrates:
 * - Custom domain-specific checked exception.
 * - Throw and throws propagation.
 */
public class DuplicateRollNumberException extends StudentAnalyticsException {

    private static final long serialVersionUID = 1L;

    private final String rollNumber;

    public DuplicateRollNumberException(String rollNumber) {
        super("A student with roll number '" + rollNumber + "' already exists in the system.");
        this.rollNumber = rollNumber;
    }

    public DuplicateRollNumberException(String rollNumber, String message) {
        super(message);
        this.rollNumber = rollNumber;
    }

    public String getRollNumber() {
        return rollNumber;
    }
}
