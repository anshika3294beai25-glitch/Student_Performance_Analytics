package com.studentanalytics.dao;

import com.studentanalytics.model.Subject;

import java.util.Optional;

/**
 * Data Access Object interface for Subject entities.
 */
public interface SubjectDao extends GenericDao<Subject, Integer> {

    /**
     * Finds a subject by unique course code.
     */
    Optional<Subject> findByCode(String code);

    /**
     * Checks if a subject code already exists.
     */
    boolean existsByCode(String code);

    /**
     * Checks if a subject code exists for a different subject ID (for updates).
     */
    boolean existsByCodeExceptId(String code, int subjectId);
}
