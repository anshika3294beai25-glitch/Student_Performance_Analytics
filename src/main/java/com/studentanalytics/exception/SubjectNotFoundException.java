package com.studentanalytics.exception;

/**
 * Unchecked exception thrown when a requested subject cannot be found.
 */
public class SubjectNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public SubjectNotFoundException(String message) {
        super(message);
    }

    public SubjectNotFoundException(int subjectId) {
        super("Subject with ID " + subjectId + " was not found.");
    }
}
