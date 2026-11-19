package com.studentanalytics.exception;

/**
 * Unchecked exception thrown when a requested student cannot be found.
 * Demonstrates:
 * - Unchecked runtime exception design.
 */
public class StudentNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public StudentNotFoundException(String message) {
        super(message);
    }

    public StudentNotFoundException(int studentId) {
        super("Student with ID " + studentId + " was not found.");
    }
}
