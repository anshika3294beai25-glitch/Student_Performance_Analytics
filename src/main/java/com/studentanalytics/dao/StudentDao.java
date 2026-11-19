package com.studentanalytics.dao;

import com.studentanalytics.model.Student;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for Student entities.
 * Demonstrates:
 * - Interface inheritance.
 * - Specialized query contracts.
 */
public interface StudentDao extends GenericDao<Student, Integer> {

    /**
     * Finds a student by unique roll number.
     */
    Optional<Student> findByRollNumber(String rollNumber);

    /**
     * Checks if a roll number is already in use.
     */
    boolean existsByRollNumber(String rollNumber);

    /**
     * Checks if a roll number is used by another student (excluding the given ID during updates).
     */
    boolean existsByRollNumberExceptId(String rollNumber, int studentId);

    /**
     * Retrieves all students belonging to a specific section.
     */
    List<Student> findBySection(String section);

    /**
     * Searches students by roll number, name, or course keyword.
     */
    List<Student> search(String keyword);
}
