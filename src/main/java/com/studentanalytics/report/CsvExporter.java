package com.studentanalytics.report;

import com.studentanalytics.model.Mark;
import com.studentanalytics.model.Student;
import com.studentanalytics.model.StudentPerformance;
import com.studentanalytics.model.Subject;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Handles exporting academic data to CSV format.
 * Demonstrates:
 * - File I/O: FileWriter, BufferedWriter.
 * - Exception-safe resource handling using try-with-resources.
 */
public class CsvExporter {

    public static void exportStudentsToCsv(List<Student> students, File targetFile) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(targetFile, StandardCharsets.UTF_8))) {
            writer.write("StudentID,RollNumber,Name,Course,Section,Email");
            writer.newLine();

            for (Student s : students) {
                writer.write(String.format("%d,%s,%s,%s,%s,%s",
                        s.getStudentId(),
                        escapeCsv(s.getRollNumber()),
                        escapeCsv(s.getName()),
                        escapeCsv(s.getCourse()),
                        escapeCsv(s.getSection()),
                        escapeCsv(s.getEmail())
                ));
                writer.newLine();
            }
        }
    }

    public static void exportPerformanceReportToCsv(List<StudentPerformance> performances, List<Subject> subjects, File targetFile) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(targetFile, StandardCharsets.UTF_8))) {
            // Header
            StringBuilder header = new StringBuilder("Rank,RollNumber,Name,Course,Section");
            for (Subject sub : subjects) {
                header.append(",").append(escapeCsv(sub.getCode() + " (" + sub.getMaxMarks() + ")"));
            }
            header.append(",TotalObtained,TotalMax,Percentage,Grade,GPA,Status");
            writer.write(header.toString());
            writer.newLine();

            // Data rows
            for (StudentPerformance p : performances) {
                Student s = p.getStudent();
                StringBuilder row = new StringBuilder();
                row.append(p.getRank()).append(",");
                row.append(escapeCsv(s.getRollNumber())).append(",");
                row.append(escapeCsv(s.getName())).append(",");
                row.append(escapeCsv(s.getCourse())).append(",");
                row.append(escapeCsv(s.getSection()));

                for (Subject sub : subjects) {
                    Mark m = p.getMarksMap().get(sub);
                    row.append(",");
                    if (m != null) {
                        if (m.isAbsent()) {
                            row.append("ABSENT");
                        } else if (m.hasNumericScore()) {
                            row.append(m.getScore());
                        } else {
                            row.append("N/A");
                        }
                    } else {
                        row.append("N/A");
                    }
                }

                row.append(String.format(",%.2f,%.2f,%.2f,%s,%.2f,%s",
                        p.getTotalObtainedMarks(),
                        p.getTotalMaxMarks(),
                        p.getPercentage(),
                        p.getGrade(),
                        p.getGpa(),
                        p.isPassed() ? "PASS" : "FAIL"
                ));

                writer.write(row.toString());
                writer.newLine();
            }
        }
    }

    private static String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
