package com.studentanalytics.service;

import com.studentanalytics.dao.JdbcStudentDao;
import com.studentanalytics.dao.StudentDao;
import com.studentanalytics.exception.DuplicateRollNumberException;
import com.studentanalytics.exception.StudentNotFoundException;
import com.studentanalytics.model.Student;
import com.studentanalytics.util.ValidationUtil;

import java.util.List;
import java.util.Optional;

/**
 * Service handling Student domain operations.
 * Demonstrates:
 * - Layered architecture: Service layer encapsulating business rules and validation.
 * - Custom checked exception throwing and propagation.
 * - Unchecked exception handling.
 */
public class StudentService {

    private final StudentDao studentDao;

    public StudentService() {
        this(new JdbcStudentDao());
    }

    public StudentService(StudentDao studentDao) {
        this.studentDao = studentDao;
    }

    public Student addStudent(Student student) throws DuplicateRollNumberException {
        if (student == null) {
            throw new IllegalArgumentException("Student object cannot be null.");
        }

        String roll = ValidationUtil.validateAndSanitizeRollNumber(student.getRollNumber());
        String name = ValidationUtil.validateAndSanitizeName(student.getName());
        String email = ValidationUtil.validateAndSanitizeEmail(student.getEmail());

        student.setRollNumber(roll);
        student.setName(name);
        student.setEmail(email);

        if (studentDao.existsByRollNumber(roll)) {
            throw new DuplicateRollNumberException(roll);
        }

        return studentDao.save(student);
    }

    public boolean updateStudent(Student student) throws DuplicateRollNumberException {
        if (student == null) {
            throw new IllegalArgumentException("Student object cannot be null.");
        }
        if (student.getStudentId() <= 0) {
            throw new IllegalArgumentException("Invalid student ID for update: " + student.getStudentId());
        }

        String roll = ValidationUtil.validateAndSanitizeRollNumber(student.getRollNumber());
        String name = ValidationUtil.validateAndSanitizeName(student.getName());
        String email = ValidationUtil.validateAndSanitizeEmail(student.getEmail());

        student.setRollNumber(roll);
        student.setName(name);
        student.setEmail(email);

        if (studentDao.existsByRollNumberExceptId(roll, student.getStudentId())) {
            throw new DuplicateRollNumberException(roll, "Cannot update: Roll number '" + roll + "' is already assigned to another student.");
        }

        return studentDao.update(student);
    }

    public boolean deleteStudent(int studentId) {
        if (studentId <= 0) {
            throw new IllegalArgumentException("Invalid student ID: " + studentId);
        }
        return studentDao.deleteById(studentId);
    }

    public Student getStudentById(int studentId) {
        return studentDao.findById(studentId)
                .orElseThrow(() -> new StudentNotFoundException(studentId));
    }

    public Optional<Student> findByRollNumber(String rollNumber) {
        if (rollNumber == null || rollNumber.trim().isEmpty()) {
            return Optional.empty();
        }
        return studentDao.findByRollNumber(rollNumber.trim());
    }

    public List<Student> getAllStudents() {
        return studentDao.findAll();
    }

    public List<Student> getStudentsBySection(String section) {
        if (section == null || section.trim().isEmpty()) {
            return getAllStudents();
        }
        return studentDao.findBySection(section.trim());
    }

    public List<Student> searchStudents(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllStudents();
        }
        return studentDao.search(keyword.trim());
    }

    public long getTotalStudentCount() {
        return studentDao.count();
    }
}
