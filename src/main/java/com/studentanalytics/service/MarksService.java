package com.studentanalytics.service;

import com.studentanalytics.dao.JdbcMarkDao;
import com.studentanalytics.dao.MarkDao;
import com.studentanalytics.exception.InvalidMarksException;
import com.studentanalytics.exception.StudentNotFoundException;
import com.studentanalytics.exception.SubjectNotFoundException;
import com.studentanalytics.model.Mark;
import com.studentanalytics.model.Subject;
import com.studentanalytics.util.ValidationUtil;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service managing marks entry, updates, batch processing, and validation.
 */
public class MarksService {

    private final MarkDao markDao;
    private final StudentService studentService;
    private final SubjectService subjectService;

    public MarksService(StudentService studentService, SubjectService subjectService) {
        this(new JdbcMarkDao(), studentService, subjectService);
    }

    public MarksService(MarkDao markDao, StudentService studentService, SubjectService subjectService) {
        this.markDao = markDao;
        this.studentService = studentService;
        this.subjectService = subjectService;
    }

    public boolean recordMark(int studentId, int subjectId, Double score, boolean isAbsent, String remarks)
            throws InvalidMarksException {

        // Validate entity existence
        studentService.getStudentById(studentId); // throws StudentNotFoundException
        Subject subject = subjectService.getSubjectById(subjectId); // throws SubjectNotFoundException

        // Validate marks against subject max marks
        ValidationUtil.validateScore(score, subject.getMaxMarks(), isAbsent);

        Mark mark = new Mark(studentId, subjectId, isAbsent ? null : score, isAbsent, remarks);
        return markDao.saveOrUpdate(mark);
    }

    public int batchRecordMarks(List<Mark> marks) throws InvalidMarksException {
        if (marks == null || marks.isEmpty()) {
            return 0;
        }

        // Validate all entries before persisting
        for (Mark m : marks) {
            Subject subject = subjectService.getSubjectById(m.getSubjectId());
            ValidationUtil.validateScore(m.getScore(), subject.getMaxMarks(), m.isAbsent());
        }

        return markDao.batchSaveOrUpdate(marks);
    }

    public List<Mark> getMarksForStudent(int studentId) {
        return markDao.findByStudentId(studentId);
    }

    public List<Mark> getMarksForSubject(int subjectId) {
        return markDao.findBySubjectId(subjectId);
    }

    public Optional<Mark> getMark(int studentId, int subjectId) {
        return markDao.findByStudentAndSubject(studentId, subjectId);
    }

    public boolean deleteMark(int studentId, int subjectId) {
        return markDao.deleteByStudentAndSubject(studentId, subjectId);
    }

    public Map<Integer, Map<Integer, Mark>> getAllMarksMatrix() {
        return markDao.findAllMarksMatrix();
    }
}
