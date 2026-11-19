package com.studentanalytics;

import com.studentanalytics.model.Student;
import com.studentanalytics.report.CsvExporter;
import com.studentanalytics.report.CsvImporter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("File Handling, CSV & Report Tests")
class CsvAndReportTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Should export student records to CSV and import them back reliably")
    void testCsvExportAndImport() throws IOException {
        File csvFile = tempDir.resolve("test_students.csv").toFile();

        List<Student> original = List.of(
                new Student("2410999901", "Priya Sharma", "B.E. CSE", "AIML-A", "priya@test.com"),
                new Student("2410999902", "Rahul Dravid", "B.E. CSE", "AIML-B", "rahul@test.com")
        );

        // Export
        CsvExporter.exportStudentsToCsv(original, csvFile);
        assertTrue(csvFile.exists());
        assertTrue(csvFile.length() > 0);

        // Import
        CsvImporter.ImportResult result = CsvImporter.importStudentsFromCsv(csvFile);
        assertEquals(2, result.getSuccessCount());
        assertEquals("2410999901", result.getStudents().get(0).getRollNumber());
        assertEquals("Priya Sharma", result.getStudents().get(0).getName());
        assertEquals("Rahul Dravid", result.getStudents().get(1).getName());
    }

    @Test
    @DisplayName("Should demonstrate StreamTokenizer parsing tokens from a file")
    void testStreamTokenizer() throws IOException {
        File tokenFile = tempDir.resolve("tokens.txt").toFile();
        try (FileWriter fw = new FileWriter(tokenFile)) {
            fw.write("STUDENT 2410991001 95.5 \n");
        }

        List<String> tokens = CsvImporter.tokenizeFile(tokenFile);
        assertNotNull(tokens);
        assertTrue(tokens.contains("WORD: STUDENT"));
        assertTrue(tokens.contains("NUMBER: 2.410991001E9") || tokens.stream().anyMatch(t -> t.contains("2410991001")));
    }
}
