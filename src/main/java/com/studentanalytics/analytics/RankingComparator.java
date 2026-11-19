package com.studentanalytics.analytics;

import com.studentanalytics.model.StudentPerformance;

import java.util.Comparator;

/**
 * Deterministic Comparator for academic student rankings.
 * Demonstrates:
 * - Comparator interface, method chaining (thenComparing), Lambda expressions.
 * - Deterministic tie-breaking policy:
 *   1. Percentage (descending)
 *   2. Total Marks Obtained (descending)
 *   3. Roll Number (natural ascending alphanumeric order)
 */
public class RankingComparator implements Comparator<StudentPerformance> {

    @Override
    public int compare(StudentPerformance p1, StudentPerformance p2) {
        if (p1 == p2) return 0;
        if (p1 == null) return 1;
        if (p2 == null) return -1;

        // Primary: Percentage (descending)
        int cmp = Double.compare(p2.getPercentage(), p1.getPercentage());
        if (cmp != 0) {
            return cmp;
        }

        // Secondary: Total Marks (descending)
        cmp = Double.compare(p2.getTotalObtainedMarks(), p1.getTotalObtainedMarks());
        if (cmp != 0) {
            return cmp;
        }

        // Tertiary: Roll Number (ascending - deterministic tie-breaker)
        String roll1 = p1.getStudent() != null ? p1.getStudent().getRollNumber() : "";
        String roll2 = p2.getStudent() != null ? p2.getStudent().getRollNumber() : "";
        return roll1.compareToIgnoreCase(roll2);
    }
}
