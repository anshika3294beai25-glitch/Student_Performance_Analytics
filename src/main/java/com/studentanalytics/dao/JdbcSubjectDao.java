package com.studentanalytics.dao;

import com.studentanalytics.database.DatabaseManager;
import com.studentanalytics.exception.DatabaseOperationException;
import com.studentanalytics.model.Subject;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of SubjectDao.
 */
public class JdbcSubjectDao implements SubjectDao {

    private final DatabaseManager dbManager;

    public JdbcSubjectDao() {
        this(DatabaseManager.getInstance());
    }

    public JdbcSubjectDao(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    @Override
    public Subject save(Subject subject) {
        String sql = "INSERT INTO subjects (code, name, max_marks, passing_marks, credits) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, subject.getCode());
            ps.setString(2, subject.getName());
            ps.setDouble(3, subject.getMaxMarks());
            ps.setDouble(4, subject.getPassingMarks());
            ps.setInt(5, subject.getCredits());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        subject.setSubjectId(rs.getInt(1));
                    }
                }
            }
            return subject;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error saving subject " + subject.getCode() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Subject> findById(Integer id) {
        String sql = "SELECT subject_id, code, name, max_marks, passing_marks, credits FROM subjects WHERE subject_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToSubject(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error finding subject by ID " + id + ": " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Subject> findByCode(String code) {
        String sql = "SELECT subject_id, code, name, max_marks, passing_marks, credits FROM subjects WHERE LOWER(code) = LOWER(?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, code != null ? code.trim() : "");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToSubject(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error finding subject by code " + code + ": " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existsByCode(String code) {
        String sql = "SELECT COUNT(*) FROM subjects WHERE LOWER(code) = LOWER(?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, code != null ? code.trim() : "");
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error checking subject code existence: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existsByCodeExceptId(String code, int subjectId) {
        String sql = "SELECT COUNT(*) FROM subjects WHERE LOWER(code) = LOWER(?) AND subject_id <> ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, code != null ? code.trim() : "");
            ps.setInt(2, subjectId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error checking subject code collision: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Subject> findAll() {
        String sql = "SELECT subject_id, code, name, max_marks, passing_marks, credits FROM subjects ORDER BY code ASC";
        List<Subject> list = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapRowToSubject(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error retrieving all subjects: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean update(Subject subject) {
        String sql = "UPDATE subjects SET code = ?, name = ?, max_marks = ?, passing_marks = ?, credits = ? WHERE subject_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, subject.getCode());
            ps.setString(2, subject.getName());
            ps.setDouble(3, subject.getMaxMarks());
            ps.setDouble(4, subject.getPassingMarks());
            ps.setInt(5, subject.getCredits());
            ps.setInt(6, subject.getSubjectId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error updating subject ID " + subject.getSubjectId() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM subjects WHERE subject_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error deleting subject ID " + id + ": " + e.getMessage(), e);
        }
    }

    @Override
    public long count() {
        String sql = "SELECT COUNT(*) FROM subjects";
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            return rs.next() ? rs.getLong(1) : 0L;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error counting subjects: " + e.getMessage(), e);
        }
    }

    @Override
    public <S extends Subject> List<S> saveAll(Iterable<S> entities) {
        List<S> saved = new ArrayList<>();
        dbManager.executeInTransaction(conn -> {
            String sql = "INSERT INTO subjects (code, name, max_marks, passing_marks, credits) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                for (S s : entities) {
                    ps.setString(1, s.getCode());
                    ps.setString(2, s.getName());
                    ps.setDouble(3, s.getMaxMarks());
                    ps.setDouble(4, s.getPassingMarks());
                    ps.setInt(5, s.getCredits());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            s.setSubjectId(rs.getInt(1));
                        }
                    }
                    saved.add(s);
                }
            }
            return saved;
        });
        return saved;
    }

    private Subject mapRowToSubject(ResultSet rs) throws SQLException {
        Subject s = new Subject();
        s.setSubjectId(rs.getInt("subject_id"));
        s.setCode(rs.getString("code"));
        s.setName(rs.getString("name"));
        s.setMaxMarks(rs.getDouble("max_marks"));
        s.setPassingMarks(rs.getDouble("passing_marks"));
        s.setCredits(rs.getInt("credits"));
        return s;
    }
}
