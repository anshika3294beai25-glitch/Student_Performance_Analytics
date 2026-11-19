package com.studentanalytics.exception;

/**
 * Base checked exception for the Student Performance Analytics Tool.
 * Demonstrates:
 * - Exception hierarchy, custom checked exceptions, exception chaining.
 */
public class StudentAnalyticsException extends Exception {

    private static final long serialVersionUID = 1L;

    public StudentAnalyticsException(String message) {
        super(message);
    }

    public StudentAnalyticsException(String message, Throwable cause) {
        super(message, cause);
    }
}
