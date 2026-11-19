package com.studentanalytics.demo;

import com.studentanalytics.model.Mark;
import com.studentanalytics.model.Student;
import com.studentanalytics.model.Subject;
import com.studentanalytics.service.MarksService;
import com.studentanalytics.service.StudentService;
import com.studentanalytics.service.SubjectService;

import java.util.ArrayList;
import java.util.List;

/**
 * Populates realistic academic demo data for Chitkara University B.E. CSE (AI & ML).
 * Demonstrates:
 * - Realistic testing data setup.
 * - Multi-subject scoring variations including top performers, border passes, and absent cases.
 */
public class SampleDataGenerator {

    private final StudentService studentService;
    private final SubjectService subjectService;
    private final MarksService marksService;

    public SampleDataGenerator(StudentService studentService, SubjectService subjectService, MarksService marksService) {
        this.studentService = studentService;
        this.subjectService = subjectService;
        this.marksService = marksService;
    }

    public synchronized void seedDemoDataIfEmpty() {
        if (studentService.getTotalStudentCount() == 0) {
            seedDemoData();
        }
    }

    public synchronized void seedDemoData() {
        // 1. Create Academic Subjects
        List<Subject> subjects = new ArrayList<>();
        subjects.add(new Subject("25CSE0202", "Programming in Java", 100.0, 40.0, 4));
        subjects.add(new Subject("25CSE0201", "Data Structures & Algorithms", 100.0, 40.0, 4));
        subjects.add(new Subject("25MAT0203", "Discrete Mathematics", 100.0, 40.0, 4));
        subjects.add(new Subject("25AIM0201", "AI & Machine Learning Foundations", 100.0, 40.0, 3));
        subjects.add(new Subject("25CSE0204", "Computer Communication Networks", 75.0, 30.0, 3));

        List<Subject> createdSubjects = new ArrayList<>();
        for (Subject sub : subjects) {
            createdSubjects.add(subjectService.findByCode(sub.getCode()).orElseGet(() -> subjectService.addSubject(sub)));
        }

        // 2. Create Students across Sections A, B, C
        String course = "B.E. CSE (AI & ML)";
        Object[][] studentData = {
                {"2410991001", "Aarav Sharma", "AIML-A", "aarav.sharma@chitkara.edu.in"},
                {"2410991002", "Diya Patel", "AIML-A", "diya.patel@chitkara.edu.in"},
                {"2410991003", "Ishaan Verma", "AIML-A", "ishaan.verma@chitkara.edu.in"},
                {"2410991004", "Ananya Gupta", "AIML-A", "ananya.gupta@chitkara.edu.in"},
                {"2410991005", "Rohan Mehta", "AIML-A", "rohan.mehta@chitkara.edu.in"},
                {"2410991006", "Kavya Nair", "AIML-A", "kavya.nair@chitkara.edu.in"},
                {"2410991007", "Kabir Singh", "AIML-B", "kabir.singh@chitkara.edu.in"},
                {"2410991008", "Meera Joshi", "AIML-B", "meera.joshi@chitkara.edu.in"},
                {"2410991009", "Arjun Reddy", "AIML-B", "arjun.reddy@chitkara.edu.in"},
                {"2410991010", "Pooja Malhotra", "AIML-B", "pooja.malhotra@chitkara.edu.in"},
                {"2410991011", "Aditya Kapoor", "AIML-B", "aditya.kapoor@chitkara.edu.in"},
                {"2410991012", "Sneha Roy", "AIML-B", "sneha.roy@chitkara.edu.in"},
                {"2410991013", "Siddharth Rao", "AIML-C", "siddharth.rao@chitkara.edu.in"},
                {"2410991014", "Tanvi Bhatia", "AIML-C", "tanvi.bhatia@chitkara.edu.in"},
                {"2410991015", "Vikram Chauhan", "AIML-C", "vikram.chauhan@chitkara.edu.in"},
                {"2410991016", "Riya Sen", "AIML-C", "riya.sen@chitkara.edu.in"},
                {"2410991017", "Karan Singhania", "AIML-C", "karan.singhania@chitkara.edu.in"},
                {"2410991018", "Neha Aggarwal", "AIML-C", "neha.aggarwal@chitkara.edu.in"}
        };

        List<Student> createdStudents = new ArrayList<>();
        for (Object[] row : studentData) {
            String roll = (String) row[0];
            String name = (String) row[1];
            String sec = (String) row[2];
            String email = (String) row[3];

            Student s = studentService.findByRollNumber(roll).orElseGet(() -> {
                try {
                    return studentService.addStudent(new Student(roll, name, course, sec, email));
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            });
            createdStudents.add(s);
        }

        // 3. Realistic marks matrix: [studentIndex][subjectIndex]
        // Subjects: Java(100), DSA(100), DiscreteMath(100), AIML(100), Networks(75)
        Double[][] marksMatrix = {
                {95.0, 92.0, 89.0, 96.0, 71.0}, // Aarav (A+ topper)
                {91.0, 88.0, 94.0, 90.0, 68.0}, // Diya (A+)
                {82.0, 85.0, 78.0, 86.0, 62.0}, // Ishaan (A)
                {76.0, 79.0, 72.0, 80.0, 56.0}, // Ananya (B)
                {64.0, 68.0, 62.0, 70.0, 48.0}, // Rohan (C)
                {54.0, 58.0, 52.0, 59.0, 41.0}, // Kavya (D)
                {94.0, 96.0, 90.0, 93.0, 70.0}, // Kabir (A+)
                {88.0, 84.0, 82.0, 87.0, 63.0}, // Meera (A)
                {79.0, 75.0, 81.0, 78.0, 57.0}, // Arjun (B)
                {68.0, 71.0, 65.0, 69.0, 50.0}, // Pooja (C)
                {58.0, 52.0, 55.0, 60.0, 43.0}, // Aditya (D)
                {85.0, 89.0, null, 83.0, 60.0}, // Sneha (Absent in Math exam)
                {92.0, 90.0, 93.0, 91.0, 69.0}, // Siddharth (A+)
                {84.0, 80.0, 77.0, 85.0, 61.0}, // Tanvi (A)
                {73.0, 70.0, 75.0, 72.0, 52.0}, // Vikram (B)
                {62.0, 65.0, 59.0, 64.0, 45.0}, // Riya (C)
                {51.0, 54.0, 50.0, 53.0, 39.0}, // Karan (D - borderline)
                {38.0, 42.0, 35.0, 45.0, 26.0}  // Neha (Needs improvement / F)
        };

        List<Mark> batchMarks = new ArrayList<>();
        for (int i = 0; i < createdStudents.size() && i < marksMatrix.length; i++) {
            Student s = createdStudents.get(i);
            Double[] scores = marksMatrix[i];

            for (int j = 0; j < createdSubjects.size() && j < scores.length; j++) {
                Subject sub = createdSubjects.get(j);
                Double score = scores[j];
                boolean isAbsent = (score == null);

                batchMarks.add(new Mark(s.getStudentId(), sub.getSubjectId(), score, isAbsent,
                        isAbsent ? "Medical Leave / Absent" : "Regular Exam"));
            }
        }

        try {
            marksService.batchRecordMarks(batchMarks);
        } catch (Exception e) {
            System.err.println("Warning while inserting sample marks: " + e.getMessage());
        }
    }
}
