package com.studentanalytics.service;

import com.studentanalytics.dao.JdbcSubjectDao;
import com.studentanalytics.dao.SubjectDao;
import com.studentanalytics.exception.SubjectNotFoundException;
import com.studentanalytics.model.Subject;

import java.util.List;
import java.util.Optional;

/**
 * Service managing academic subjects.
 */
public class SubjectService {

    private final SubjectDao subjectDao;

    public SubjectService() {
        this(new JdbcSubjectDao());
    }

    public SubjectService(SubjectDao subjectDao) {
        this.subjectDao = subjectDao;
    }

    public Subject addSubject(Subject subject) {
        if (subject == null) {
            throw new IllegalArgumentException("Subject cannot be null.");
        }
        if (subject.getCode() == null || subject.getCode().trim().isEmpty()) {
            throw new IllegalArgumentException("Subject code cannot be empty.");
        }
        if (subject.getName() == null || subject.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Subject name cannot be empty.");
        }
        if (subject.getMaxMarks() <= 0) {
            throw new IllegalArgumentException("Maximum marks must be positive. Provided: " + subject.getMaxMarks());
        }
        if (subject.getPassingMarks() < 0 || subject.getPassingMarks() > subject.getMaxMarks()) {
            throw new IllegalArgumentException("Passing marks must be between 0 and " + subject.getMaxMarks());
        }

        String code = subject.getCode().trim().toUpperCase();
        subject.setCode(code);
        if (subjectDao.existsByCode(code)) {
            throw new IllegalArgumentException("Subject with code '" + code + "' already exists.");
        }

        return subjectDao.save(subject);
    }

    public boolean updateSubject(Subject subject) {
        if (subject == null) {
            throw new IllegalArgumentException("Subject cannot be null.");
        }
        if (subject.getSubjectId() <= 0) {
            throw new IllegalArgumentException("Invalid subject ID: " + subject.getSubjectId());
        }
        String code = subject.getCode().trim().toUpperCase();
        subject.setCode(code);

        if (subjectDao.existsByCodeExceptId(code, subject.getSubjectId())) {
            throw new IllegalArgumentException("Subject code '" + code + "' is already in use by another subject.");
        }

        return subjectDao.update(subject);
    }

    public boolean deleteSubject(int subjectId) {
        if (subjectId <= 0) {
            throw new IllegalArgumentException("Invalid subject ID: " + subjectId);
        }
        return subjectDao.deleteById(subjectId);
    }

    public Subject getSubjectById(int subjectId) {
        return subjectDao.findById(subjectId)
                .orElseThrow(() -> new SubjectNotFoundException(subjectId));
    }

    public Optional<Subject> findByCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return Optional.empty();
        }
        return subjectDao.findByCode(code.trim().toUpperCase());
    }

    public List<Subject> getAllSubjects() {
        return subjectDao.findAll();
    }

    public long getTotalSubjectCount() {
        return subjectDao.count();
    }
}
