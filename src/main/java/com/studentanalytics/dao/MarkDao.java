package com.studentanalytics.dao;

import com.studentanalytics.model.Mark;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Data Access Object interface for Marks entities.
 */
public interface MarkDao extends GenericDao<Mark, Integer> {

    /**
     * Retrieves all marks assigned to a student.
     */
    List<Mark> findByStudentId(int studentId);

    /**
     * Retrieves all student marks for a given subject.
     */
    List<Mark> findBySubjectId(int subjectId);

    /**
     * Finds a specific mark entry for a student and subject.
     */
    Optional<Mark> findByStudentAndSubject(int studentId, int subjectId);

    /**
     * Inserts if new, or updates if already existing.
     */
    boolean saveOrUpdate(Mark mark);

    /**
     * Batch saves or updates marks in a single transaction.
     */
    int batchSaveOrUpdate(List<Mark> marks);

    /**
     * Deletes a mark entry for a specific student and subject.
     */
    boolean deleteByStudentAndSubject(int studentId, int subjectId);

    /**
     * Retrieves all marks mapped as: StudentId -> (SubjectId -> Mark).
     * High performance matrix lookup for batch analytics.
     */
    Map<Integer, Map<Integer, Mark>> findAllMarksMatrix();
}
