package com.studentanalytics.model;

import java.io.Serializable;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Encapsulates academic grading scale thresholds.
 * Configurable project grading rules (not official university rules).
 *
 * Default Scale:
 *   90.0% - 100.0%: A+ (Outstanding / GPA 10.0)
 *   80.0% - 89.99%: A  (Excellent / GPA 9.0)
 *   70.0% - 79.99%: B  (Very Good / GPA 8.0)
 *   60.0% - 69.99%: C  (Good / GPA 7.0)
 *   50.0% - 59.99%: D  (Pass / GPA 6.0)
 *   Below 50.0%:    F  (Fail / GPA 0.0)
 */
public class GradingScale implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String GRADE_A_PLUS = "A+";
    public static final String GRADE_A = "A";
    public static final String GRADE_B = "B";
    public static final String GRADE_C = "C";
    public static final String GRADE_D = "D";
    public static final String GRADE_F = "F";

    private double minAPlus = 90.0;
    private double minA = 80.0;
    private double minB = 70.0;
    private double minC = 60.0;
    private double minD = 50.0; // Minimum percentage to pass

    public GradingScale() {
    }

    public GradingScale(double minAPlus, double minA, double minB, double minC, double minD) {
        setThresholds(minAPlus, minA, minB, minC, minD);
    }

    public final void setThresholds(double minAPlus, double minA, double minB, double minC, double minD) {
        if (!(minAPlus > minA && minA > minB && minB > minC && minC > minD && minD >= 0)) {
            throw new IllegalArgumentException(
                    "Grading scale thresholds must be strictly descending and non-negative: " +
                    "A+ (" + minAPlus + ") > A (" + minA + ") > B (" + minB + ") > C (" + minC + ") > D (" + minD + ") >= 0");
        }
        this.minAPlus = minAPlus;
        this.minA = minA;
        this.minB = minB;
        this.minC = minC;
        this.minD = minD;
    }

    /**
     * Determines grade from percentage.
     */
    public String calculateGrade(double percentage) {
        if (Double.isNaN(percentage) || percentage < 0) {
            return "N/A";
        }
        if (percentage >= minAPlus) {
            return GRADE_A_PLUS;
        } else if (percentage >= minA) {
            return GRADE_A;
        } else if (percentage >= minB) {
            return GRADE_B;
        } else if (percentage >= minC) {
            return GRADE_C;
        } else if (percentage >= minD) {
            return GRADE_D;
        } else {
            return GRADE_F;
        }
    }

    /**
     * Calculates GPA on a 10.0 scale from percentage.
     */
    public double calculateGpa(double percentage) {
        if (Double.isNaN(percentage) || percentage < 0) {
            return 0.0;
        }
        if (percentage >= minAPlus) return 10.0;
        if (percentage >= minA) return 9.0;
        if (percentage >= minB) return 8.0;
        if (percentage >= minC) return 7.0;
        if (percentage >= minD) return 6.0;
        return 0.0;
    }

    public boolean isPass(double percentage) {
        return !Double.isNaN(percentage) && percentage >= minD;
    }

    public double getMinAPlus() {
        return minAPlus;
    }

    public void setMinAPlus(double minAPlus) {
        this.minAPlus = minAPlus;
    }

    public double getMinA() {
        return minA;
    }

    public void setMinA(double minA) {
        this.minA = minA;
    }

    public double getMinB() {
        return minB;
    }

    public void setMinB(double minB) {
        this.minB = minB;
    }

    public double getMinC() {
        return minC;
    }

    public void setMinC(double minC) {
        this.minC = minC;
    }

    public double getMinD() {
        return minD;
    }

    public void setMinD(double minD) {
        this.minD = minD;
    }

    /**
     * Returns an ordered map of Grade -> Minimum threshold percentage.
     * Demonstrates LinkedHashMap to preserve insertion / descending order.
     */
    public Map<String, Double> getThresholdsMap() {
        Map<String, Double> map = new LinkedHashMap<>();
        map.put(GRADE_A_PLUS, minAPlus);
        map.put(GRADE_A, minA);
        map.put(GRADE_B, minB);
        map.put(GRADE_C, minC);
        map.put(GRADE_D, minD);
        map.put(GRADE_F, 0.0);
        return Collections.unmodifiableMap(map);
    }
}
