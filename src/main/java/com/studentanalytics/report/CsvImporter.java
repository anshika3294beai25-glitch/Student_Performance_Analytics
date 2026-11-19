package com.studentanalytics.report;

import com.studentanalytics.model.Student;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles importing students and marks from CSV files.
 * Demonstrates:
 * - File I/O: FileReader, BufferedReader, FileInputStream.
 * - StreamTokenizer usage for tokenized file parsing.
 * - Input validation and graceful error skipping during batch imports.
 */
public class CsvImporter {

    public static class ImportResult {
        private final List<Student> students = new ArrayList<>();
        private final List<String> errors = new ArrayList<>();
        private int totalProcessed = 0;

        public List<Student> getStudents() {
            return students;
        }

        public List<String> getErrors() {
            return errors;
        }

        public int getTotalProcessed() {
            return totalProcessed;
        }

        public int getSuccessCount() {
            return students.size();
        }
    }

    /**
     * Imports student records from a CSV file using BufferedReader and FileReader.
     */
    public static ImportResult importStudentsFromCsv(File file) throws IOException {
        ImportResult result = new ImportResult();

        try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;
            boolean hasIdColumn = false;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                result.totalProcessed++;
                String trimmed = line.trim();

                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }

                // Check header line
                if (lineNumber == 1 && (trimmed.toLowerCase().contains("roll") || trimmed.toLowerCase().contains("name"))) {
                    String[] headerParts = parseCsvLine(trimmed);
                    if (headerParts.length > 0 && headerParts[0].toLowerCase().contains("id")) {
                        hasIdColumn = true;
                    }
                    continue;
                }

                String[] parts = parseCsvLine(trimmed);
                int offset = hasIdColumn ? 1 : 0;
                if (parts.length < offset + 4) {
                    result.errors.add("Line " + lineNumber + ": Insufficient columns.");
                    continue;
                }

                try {
                    String roll = parts[offset].trim();
                    String name = parts[offset + 1].trim();
                    String course = parts[offset + 2].trim();
                    String section = parts[offset + 3].trim().toUpperCase();
                    String email = parts.length > (offset + 4) ? parts[offset + 4].trim() : "";

                    if (roll.isEmpty() || name.isEmpty()) {
                        result.errors.add("Line " + lineNumber + ": Roll number or Name is empty.");
                        continue;
                    }

                    Student s = new Student(roll, name, course, section, email);
                    result.students.add(s);
                } catch (Exception ex) {
                    result.errors.add("Line " + lineNumber + ": " + ex.getMessage());
                }
            }
        }

        return result;
    }

    /**
     * Demonstrates parsing a file using StreamTokenizer.
     * Maps to Course Plan Syllabus Unit V: StreamTokenizer demonstration.
     */
    public static List<String> tokenizeFile(File file) throws IOException {
        List<String> tokens = new ArrayList<>();
        try (Reader r = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            StreamTokenizer tokenizer = new StreamTokenizer(r);
            tokenizer.eolIsSignificant(true);
            tokenizer.wordChars('_', '_');

            while (tokenizer.nextToken() != StreamTokenizer.TT_EOF) {
                if (tokenizer.ttype == StreamTokenizer.TT_WORD) {
                    tokens.add("WORD: " + tokenizer.sval);
                } else if (tokenizer.ttype == StreamTokenizer.TT_NUMBER) {
                    tokens.add("NUMBER: " + tokenizer.nval);
                } else if (tokenizer.ttype == StreamTokenizer.TT_EOL) {
                    tokens.add("[EOL]");
                }
            }
        }
        return tokens;
    }

    private static String[] parseCsvLine(String line) {
        List<String> list = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '\"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                list.add(sb.toString().trim());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        list.add(sb.toString().trim());
        return list.toArray(new String[0]);
    }
}
