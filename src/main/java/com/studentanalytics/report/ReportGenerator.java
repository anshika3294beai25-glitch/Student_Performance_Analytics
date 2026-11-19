package com.studentanalytics.report;

import com.studentanalytics.model.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Generates formatted printable academic evaluation reports.
 * Demonstrates:
 * - String manipulation, StringBuilder, formatted text tables.
 * - Java Date-Time API (LocalDateTime, DateTimeFormatter).
 */
public class ReportGenerator {

    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss");

    /**
     * Generates an individual student performance report card.
     */
    public static String generateIndividualStudentReport(StudentPerformance perf, List<Subject> subjects) {
        if (perf == null || perf.getStudent() == null) {
            return "No student performance data available.";
        }

        Student s = perf.getStudent();
        StringBuilder sb = new StringBuilder();
        String line = "=".repeat(78);
        String subline = "-".repeat(78);

        sb.append(line).append("\n");
        sb.append(centerText("CHITKARA UNIVERSITY - ACADEMIC REPORT CARD", 78)).append("\n");
        sb.append(centerText("Programming in Java (25CSE0202) - B.E. CSE (AI & ML)", 78)).append("\n");
        sb.append(line).append("\n");

        sb.append(String.format("Student Name : %-30s Roll Number : %s\n", s.getName(), s.getRollNumber()));
        sb.append(String.format("Course       : %-30s Section     : %s\n", s.getCourse(), s.getSection()));
        sb.append(String.format("Email        : %-30s Generated At: %s\n", s.getEmail(), LocalDateTime.now().format(TIMESTAMP_FORMAT)));
        sb.append(subline).append("\n");

        sb.append(String.format("%-10s %-32s %-12s %-12s %-10s\n", "CODE", "SUBJECT NAME", "MAX MARKS", "OBTAINED", "STATUS"));
        sb.append(subline).append("\n");

        for (Subject sub : subjects) {
            Mark m = perf.getMarksMap().get(sub);
            String scoreStr = "N/A";
            String status = "PENDING";

            if (m != null) {
                if (m.isAbsent()) {
                    scoreStr = "ABSENT";
                    status = "FAIL";
                } else if (m.hasNumericScore()) {
                    scoreStr = String.format("%.2f", m.getScore());
                    status = (m.getScore() >= sub.getPassingMarks()) ? "PASS" : "FAIL";
                }
            }

            sb.append(String.format("%-10s %-32s %-12.1f %-12s %-10s\n",
                    sub.getCode(),
                    truncate(sub.getName(), 30),
                    sub.getMaxMarks(),
                    scoreStr,
                    status));
        }

        sb.append(subline).append("\n");
        sb.append("ACADEMIC SUMMARY & EVALUATION:\n");
        sb.append(String.format("  Total Marks Obtained : %.2f / %.2f\n", perf.getTotalObtainedMarks(), perf.getTotalMaxMarks()));
        sb.append(String.format("  Overall Percentage   : %.2f%%\n", perf.getPercentage()));
        sb.append(String.format("  Letter Grade         : %s (GPA: %.1f / 10.0)\n", perf.getGrade(), perf.getGpa()));
        sb.append(String.format("  Result Status        : %s\n", perf.isPassed() ? "PASSED" : "FAILED"));
        sb.append(String.format("  Class Rank           : #%d\n", perf.getRank()));

        if (perf.getHighestSubject() != null) {
            sb.append(String.format("  Strongest Subject    : %s - %s (%.2f)\n",
                    perf.getHighestSubject().getCode(), perf.getHighestSubject().getName(), perf.getHighestScore()));
        }
        if (perf.getLowestSubject() != null) {
            sb.append(String.format("  Weakest Subject      : %s - %s (%.2f)\n",
                    perf.getLowestSubject().getCode(), perf.getLowestSubject().getName(), perf.getLowestScore()));
        }

        sb.append(line).append("\n");
        sb.append(centerText("* Chitkara University Academic Evaluation System *", 78)).append("\n");
        sb.append(line).append("\n");

        return sb.toString();
    }

    /**
     * Generates a complete class performance report.
     */
    public static String generateClassPerformanceReport(ClassAnalyticsSummary summary, List<Subject> subjects) {
        StringBuilder sb = new StringBuilder();
        String line = "=".repeat(88);
        String subline = "-".repeat(88);

        sb.append(line).append("\n");
        sb.append(centerText("CHITKARA UNIVERSITY - COMPLETE CLASS PERFORMANCE REPORT", 88)).append("\n");
        sb.append(centerText("Programming in Java (25CSE0202) - Evaluation Session", 88)).append("\n");
        sb.append(line).append("\n");

        sb.append(String.format("Generated On       : %s\n", LocalDateTime.now().format(TIMESTAMP_FORMAT)));
        sb.append(String.format("Total Students     : %-15d Total Subjects     : %d\n", summary.getTotalStudents(), summary.getTotalSubjects()));
        sb.append(String.format("Class Average      : %-15.2f%% Class Pass Rate    : %.2f%%\n", summary.getClassAveragePercentage(), summary.getClassPassRate()));
        sb.append(String.format("Highest Percentage : %-15.2f%% Lowest Percentage  : %.2f%%\n", summary.getHighestPercentage(), summary.getLowestPercentage()));
        sb.append(String.format("Total Passed       : %-15d Total Failed       : %d\n", summary.getTotalPassed(), summary.getTotalFailed()));
        sb.append(subline).append("\n");

        sb.append("GRADE DISTRIBUTION:\n");
        summary.getGradeDistribution().forEach((grade, count) -> {
            sb.append(String.format("  Grade %-4s : %-4d students  [%s]\n", grade, count, "=".repeat(Math.min(30, count.intValue()))));
        });
        sb.append(subline).append("\n");

        sb.append("SECTION-WISE AVERAGE PERCENTAGE:\n");
        summary.getSectionAverages().forEach((sec, avg) -> {
            sb.append(String.format("  Section %-5s : %.2f%%\n", sec, avg));
        });
        sb.append(subline).append("\n");

        sb.append(centerText("STUDENT ACADEMIC LEADERBOARD", 88)).append("\n");
        sb.append(subline).append("\n");
        sb.append(String.format("%-6s %-14s %-24s %-8s %-12s %-10s %-8s %-6s\n",
                "RANK", "ROLL NO", "STUDENT NAME", "SEC", "TOTAL MARKS", "PERCENT", "GRADE", "STATUS"));
        sb.append(subline).append("\n");

        for (StudentPerformance p : summary.getRankedStudents()) {
            Student s = p.getStudent();
            sb.append(String.format("#%-5d %-14s %-24s %-8s %-12.1f %-10.2f %-8s %-6s\n",
                    p.getRank(),
                    s.getRollNumber(),
                    truncate(s.getName(), 22),
                    s.getSection(),
                    p.getTotalObtainedMarks(),
                    p.getPercentage(),
                    p.getGrade(),
                    p.isPassed() ? "PASS" : "FAIL"
            ));
        }

        sb.append(line).append("\n");
        return sb.toString();
    }

    /**
     * Generates a subject-wise statistics summary report.
     */
    public static String generateSubjectStatisticsReport(Map<Subject, SubjectStatistics> statsMap) {
        StringBuilder sb = new StringBuilder();
        String line = "=".repeat(88);
        String subline = "-".repeat(88);

        sb.append(line).append("\n");
        sb.append(centerText("CHITKARA UNIVERSITY - SUBJECT-WISE STATISTICAL ANALYSIS", 88)).append("\n");
        sb.append(line).append("\n");
        sb.append(String.format("Report Generated: %s\n", LocalDateTime.now().format(TIMESTAMP_FORMAT)));
        sb.append(subline).append("\n");

        sb.append(String.format("%-10s %-28s %-8s %-8s %-8s %-8s %-8s %-10s\n",
                "CODE", "NAME", "MAX", "AVG", "HIGH", "LOW", "STD DEV", "PASS RATE"));
        sb.append(subline).append("\n");

        for (Map.Entry<Subject, SubjectStatistics> entry : statsMap.entrySet()) {
            Subject sub = entry.getKey();
            SubjectStatistics st = entry.getValue();

            sb.append(String.format("%-10s %-28s %-8.1f %-8.2f %-8.1f %-8.1f %-8.2f %-9.1f%%\n",
                    sub.getCode(),
                    truncate(sub.getName(), 26),
                    sub.getMaxMarks(),
                    st.getAverageMarks(),
                    st.getHighestScore(),
                    st.getLowestScore(),
                    st.getStandardDeviation(),
                    st.getPassRatePercentage()
            ));
        }

        sb.append(line).append("\n");
        return sb.toString();
    }

    /**
     * Generates student ranking report.
     */
    public static String generateStudentRankingReport(List<StudentPerformance> rankedList) {
        StringBuilder sb = new StringBuilder();
        String line = "=".repeat(80);
        String subline = "-".repeat(80);

        sb.append(line).append("\n");
        sb.append(centerText("CHITKARA UNIVERSITY - OFFICIAL STUDENT RANKINGS", 80)).append("\n");
        sb.append(line).append("\n");
        sb.append(String.format("Evaluation Date: %s | Total Ranked Students: %d\n",
                LocalDateTime.now().format(TIMESTAMP_FORMAT), rankedList.size()));
        sb.append("Tie-Breaking Rule: 1) Percentage Descending -> 2) Total Marks -> 3) Roll Number\n");
        sb.append(subline).append("\n");

        sb.append(String.format("%-6s %-16s %-28s %-8s %-10s %-6s\n",
                "RANK", "ROLL NUMBER", "STUDENT NAME", "SECTION", "PERCENTAGE", "GRADE"));
        sb.append(subline).append("\n");

        for (StudentPerformance p : rankedList) {
            sb.append(String.format("#%-5d %-16s %-28s %-8s %-10.2f %-6s\n",
                    p.getRank(),
                    p.getStudent().getRollNumber(),
                    truncate(p.getStudent().getName(), 26),
                    p.getStudent().getSection(),
                    p.getPercentage(),
                    p.getGrade()
            ));
        }

        sb.append(line).append("\n");
        return sb.toString();
    }

    private static String centerText(String text, int width) {
        if (text.length() >= width) return text;
        int padding = (width - text.length()) / 2;
        return " ".repeat(padding) + text;
    }

    private static String truncate(String text, int maxLen) {
        if (text == null) return "";
        if (text.length() <= maxLen) return text;
        return text.substring(0, maxLen - 3) + "...";
    }
}
