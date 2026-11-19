package com.studentanalytics;

import com.studentanalytics.database.DatabaseManager;
import com.studentanalytics.exception.DuplicateRollNumberException;
import com.studentanalytics.exception.InvalidMarksException;
import com.studentanalytics.model.Mark;
import com.studentanalytics.model.Student;
import com.studentanalytics.model.Subject;
import com.studentanalytics.service.MarksService;
import com.studentanalytics.service.StudentService;
import com.studentanalytics.service.SubjectService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Subject & Marks Service Tests")
class SubjectAndMarksServiceTest {

    private StudentService studentService;
    private SubjectService subjectService;
    private MarksService marksService;

    @BeforeEach
    void setUp() {
        DatabaseManager.getInstance().initializeDatabase();
        studentService = new StudentService();
        subjectService = new SubjectService();
        marksService = new MarksService(studentService, subjectService);
    }

    @Test
    @DisplayName("Should successfully create subject and reject negative or zero max marks")
    void testSubjectValidation() {
        assertThrows(IllegalArgumentException.class, () -> new Subject("INV1", "Bad Sub", 0.0, 0.0, 4));
        assertThrows(IllegalArgumentException.class, () -> new Subject("INV2", "Bad Sub", -50.0, 0.0, 4));
        assertThrows(IllegalArgumentException.class, () -> new Subject("INV3", "Bad Sub", 100.0, 110.0, 4));

        Subject valid = new Subject("SUB_T_" + System.currentTimeMillis(), "Test Course", 100.0, 40.0, 4);
        Subject saved = subjectService.addSubject(valid);
        assertNotNull(saved);
        assertTrue(saved.getSubjectId() > 0);

        // Cleanup
        subjectService.deleteSubject(saved.getSubjectId());
    }

    @Test
    @DisplayName("Should record marks, reject negative marks, and reject scores exceeding maximum")
    void testMarksValidation() throws DuplicateRollNumberException, InvalidMarksException {
        String roll = "MARKS_STU_" + System.currentTimeMillis();
        Student student = studentService.addStudent(new Student(roll, "Marks Tester", "B.E. CSE", "AIML-A", "test@test.com"));

        String subCode = "SUB_M_" + System.currentTimeMillis();
        Subject subject = subjectService.addSubject(new Subject(subCode, "Marks Subject", 75.0, 30.0, 3));

        // 1. Valid mark entry
        boolean recorded = marksService.recordMark(student.getStudentId(), subject.getSubjectId(), 65.5, false, "Good performance");
        assertTrue(recorded);

        Optional<Mark> markOpt = marksService.getMark(student.getStudentId(), subject.getSubjectId());
        assertTrue(markOpt.isPresent());
        assertEquals(65.5, markOpt.get().getScore());
        assertFalse(markOpt.get().isAbsent());

        // 2. Reject negative score
        assertThrows(InvalidMarksException.class, () ->
                marksService.recordMark(student.getStudentId(), subject.getSubjectId(), -10.0, false, "Negative"));

        // 3. Reject score > maxMarks (75.0)
        assertThrows(InvalidMarksException.class, () ->
                marksService.recordMark(student.getStudentId(), subject.getSubjectId(), 76.0, false, "Exceeds max"));

        // 4. Mark absent
        marksService.recordMark(student.getStudentId(), subject.getSubjectId(), null, true, "Medical absent");
        Optional<Mark> absentOpt = marksService.getMark(student.getStudentId(), subject.getSubjectId());
        assertTrue(absentOpt.isPresent());
        assertTrue(absentOpt.get().isAbsent());
        assertNull(absentOpt.get().getScore());

        // Cleanup
        studentService.deleteStudent(student.getStudentId());
        subjectService.deleteSubject(subject.getSubjectId());
    }
}
