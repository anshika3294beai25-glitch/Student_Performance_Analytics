package com.studentanalytics;

import com.studentanalytics.database.DatabaseManager;
import com.studentanalytics.exception.DuplicateRollNumberException;
import com.studentanalytics.exception.StudentNotFoundException;
import com.studentanalytics.model.Student;
import com.studentanalytics.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Student Service & Validation Tests")
class StudentServiceTest {

    private StudentService studentService;

    @BeforeEach
    void setUp() {
        DatabaseManager.getInstance().initializeDatabase();
        studentService = new StudentService();
    }

    @Test
    @DisplayName("Should successfully add a new student with valid attributes")
    void testAddStudentSuccess() throws DuplicateRollNumberException {
        String uniqueRoll = "TEST_ROLL_" + System.currentTimeMillis();
        Student s = new Student(uniqueRoll, "Manpreet Kaur", "B.E. CSE", "AIML-A", "manpreet@test.com");

        Student saved = studentService.addStudent(s);

        assertNotNull(saved);
        assertTrue(saved.getStudentId() > 0);
        assertEquals(uniqueRoll, saved.getRollNumber());

        Optional<Student> found = studentService.findByRollNumber(uniqueRoll);
        assertTrue(found.isPresent());
        assertEquals("Manpreet Kaur", found.get().getName());

        // Cleanup
        studentService.deleteStudent(saved.getStudentId());
    }

    @Test
    @DisplayName("Should throw DuplicateRollNumberException when adding duplicate roll number")
    void testDuplicateRollNumberThrowsException() throws DuplicateRollNumberException {
        String roll = "DUP_ROLL_" + System.currentTimeMillis();
        Student s1 = new Student(roll, "Student One", "B.E. CSE", "AIML-A", "s1@test.com");
        Student saved1 = studentService.addStudent(s1);

        Student s2 = new Student(roll, "Student Two", "B.E. CSE", "AIML-B", "s2@test.com");
        assertThrows(DuplicateRollNumberException.class, () -> studentService.addStudent(s2));

        // Cleanup
        studentService.deleteStudent(saved1.getStudentId());
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when student name or roll number is blank")
    void testInvalidStudentInputs() {
        Student emptyRoll = new Student("", "Valid Name", "B.E. CSE", "AIML-A", "test@test.com");
        assertThrows(IllegalArgumentException.class, () -> studentService.addStudent(emptyRoll));

        Student emptyName = new Student("ROLL123", "", "B.E. CSE", "AIML-A", "test@test.com");
        assertThrows(IllegalArgumentException.class, () -> studentService.addStudent(emptyName));
    }

    @Test
    @DisplayName("Should search students by keyword and filter by section")
    void testSearchAndFilter() throws DuplicateRollNumberException {
        String r1 = "SRCH_1_" + System.currentTimeMillis();
        String r2 = "SRCH_2_" + System.currentTimeMillis();

        Student s1 = studentService.addStudent(new Student(r1, "Deepak Singla", "B.E. CSE", "SEC-Z", "deepak@test.com"));
        Student s2 = studentService.addStudent(new Student(r2, "Simran Walia", "B.E. CSE", "SEC-Z", "simran@test.com"));

        List<Student> secList = studentService.getStudentsBySection("SEC-Z");
        assertTrue(secList.size() >= 2);

        List<Student> searchResults = studentService.searchStudents("Deepak");
        assertTrue(searchResults.stream().anyMatch(st -> st.getRollNumber().equals(r1)));

        // Cleanup
        studentService.deleteStudent(s1.getStudentId());
        studentService.deleteStudent(s2.getStudentId());
    }

    @Test
    @DisplayName("Should throw StudentNotFoundException when querying non-existent student ID")
    void testStudentNotFound() {
        assertThrows(StudentNotFoundException.class, () -> studentService.getStudentById(999999));
    }
}
