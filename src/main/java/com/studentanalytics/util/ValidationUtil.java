package com.studentanalytics.util;

import com.studentanalytics.exception.InvalidMarksException;

import java.util.regex.Pattern;

/**
 * Utility class for domain validation and text sanitization.
 * Demonstrates:
 * - Core Java: String manipulation, regex matching, StringBuilder/StringBuffer usage.
 * - Input validation and custom exception triggering.
 */
public final class ValidationUtil {

    private static final Pattern ROLL_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{2,32}$");
    private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Za-z\\s.'-]{2,100}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");

    private ValidationUtil() {
        // Private constructor for static utility class
    }

    public static String validateAndSanitizeRollNumber(String rollNumber) {
        if (rollNumber == null || rollNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Roll number cannot be empty or null.");
        }
        String sanitized = rollNumber.trim();
        if (!ROLL_PATTERN.matcher(sanitized).matches()) {
            throw new IllegalArgumentException("Roll number '" + sanitized + "' contains invalid characters. Use alphanumeric, dashes or underscores.");
        }
        return sanitized;
    }

    public static String validateAndSanitizeName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Student name cannot be empty or null.");
        }
        String sanitized = name.trim();
        if (!NAME_PATTERN.matcher(sanitized).matches()) {
            throw new IllegalArgumentException("Student name '" + sanitized + "' contains invalid characters.");
        }
        return sanitized;
    }

    public static String validateAndSanitizeEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return "";
        }
        String sanitized = email.trim().toLowerCase();
        if (!EMAIL_PATTERN.matcher(sanitized).matches()) {
            throw new IllegalArgumentException("Invalid email format: '" + sanitized + "'");
        }
        return sanitized;
    }

    public static void validateScore(Double score, double maxMarks, boolean isAbsent) throws InvalidMarksException {
        if (maxMarks <= 0) {
            throw new InvalidMarksException("Maximum marks must be positive (> 0). Given: " + maxMarks);
        }
        if (isAbsent) {
            return; // absent students have null/exempt score
        }
        if (score == null) {
            // Missing mark is allowed as incomplete, but not evaluated
            return;
        }
        if (score < 0.0) {
            throw new InvalidMarksException(score, maxMarks, "Marks cannot be negative. Entered: " + score);
        }
        if (score > maxMarks) {
            throw new InvalidMarksException(score, maxMarks,
                    String.format("Entered mark (%.2f) exceeds maximum allowed marks (%.2f).", score, maxMarks));
        }
    }

    /**
     * Demonstrates StringBuffer for thread-safe mutable string operations.
     */
    public static String formatAuditLog(String action, String entity, String identifier) {
        StringBuffer sb = new StringBuffer();
        sb.append("[").append(java.time.LocalDateTime.now()).append("] ");
        sb.append(action.toUpperCase()).append(" ");
        sb.append(entity).append(" - ID: ");
        sb.append(identifier);
        return sb.toString();
    }
}
