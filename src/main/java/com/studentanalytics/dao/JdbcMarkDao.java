package com.studentanalytics.dao;

import com.studentanalytics.database.DatabaseManager;
import com.studentanalytics.exception.DatabaseOperationException;
import com.studentanalytics.model.Mark;

import java.sql.*;
import java.util.*;

/**
 * JDBC implementation of MarkDao.
 * Demonstrates:
 * - Upsert pattern (Insert or Update on conflict/key existence).
 * - Multi-record transaction with batching (ps.addBatch(), ps.executeBatch()).
 * - Matrix mapping for O(1) multi-dimensional score lookups.
 */
public class JdbcMarkDao implements MarkDao {

    private final DatabaseManager dbManager;

    public JdbcMarkDao() {
        this(DatabaseManager.getInstance());
    }

    public JdbcMarkDao(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    @Override
    public Mark save(Mark mark) {
        String sql = "INSERT INTO marks (student_id, subject_id, score, is_absent, remarks) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            bindMarkParameters(ps, mark);

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        mark.setMarkId(rs.getInt(1));
                    }
                }
            }
            return mark;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error saving mark: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Mark> findById(Integer id) {
        String sql = "SELECT mark_id, student_id, subject_id, score, is_absent, remarks FROM marks WHERE mark_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToMark(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error finding mark ID " + id + ": " + e.getMessage(), e);
        }
    }

    @Override
    public List<Mark> findByStudentId(int studentId) {
        String sql = "SELECT mark_id, student_id, subject_id, score, is_absent, remarks FROM marks WHERE student_id = ?";
        List<Mark> list = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToMark(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error finding marks for student " + studentId + ": " + e.getMessage(), e);
        }
    }

    @Override
    public List<Mark> findBySubjectId(int subjectId) {
        String sql = "SELECT mark_id, student_id, subject_id, score, is_absent, remarks FROM marks WHERE subject_id = ?";
        List<Mark> list = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, subjectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToMark(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error finding marks for subject " + subjectId + ": " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Mark> findByStudentAndSubject(int studentId, int subjectId) {
        String sql = "SELECT mark_id, student_id, subject_id, score, is_absent, remarks FROM marks WHERE student_id = ? AND subject_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.setInt(2, subjectId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToMark(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error finding mark for student " + studentId + " and subject " + subjectId + ": " + e.getMessage(), e);
        }
    }

    @Override
    public boolean saveOrUpdate(Mark mark) {
        Optional<Mark> existing = findByStudentAndSubject(mark.getStudentId(), mark.getSubjectId());
        if (existing.isPresent()) {
            mark.setMarkId(existing.get().getMarkId());
            return update(mark);
        } else {
            save(mark);
            return true;
        }
    }

    @Override
    public int batchSaveOrUpdate(List<Mark> marks) {
        if (marks == null || marks.isEmpty()) {
            return 0;
        }
        return dbManager.executeInTransaction(conn -> {
            int count = 0;
            String selectSql = "SELECT mark_id FROM marks WHERE student_id = ? AND subject_id = ?";
            String insertSql = "INSERT INTO marks (student_id, subject_id, score, is_absent, remarks) VALUES (?, ?, ?, ?, ?)";
            String updateSql = "UPDATE marks SET score = ?, is_absent = ?, remarks = ? WHERE mark_id = ?";

            try (PreparedStatement psSelect = conn.prepareStatement(selectSql);
                 PreparedStatement psInsert = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement psUpdate = conn.prepareStatement(updateSql)) {

                for (Mark m : marks) {
                    psSelect.setInt(1, m.getStudentId());
                    psSelect.setInt(2, m.getSubjectId());
                    Integer existingMarkId = null;
                    try (ResultSet rs = psSelect.executeQuery()) {
                        if (rs.next()) {
                            existingMarkId = rs.getInt(1);
                        }
                    }

                    if (existingMarkId != null) {
                        m.setMarkId(existingMarkId);
                        if (m.isAbsent() || m.getScore() == null) {
                            psUpdate.setNull(1, Types.DOUBLE);
                        } else {
                            psUpdate.setDouble(1, m.getScore());
                        }
                        psUpdate.setBoolean(2, m.isAbsent());
                        psUpdate.setString(3, m.getRemarks());
                        psUpdate.setInt(4, existingMarkId);
                        psUpdate.addBatch();
                    } else {
                        bindMarkParameters(psInsert, m);
                        psInsert.addBatch();
                    }
                    count++;
                }

                psInsert.executeBatch();
                psUpdate.executeBatch();
            }
            return count;
        });
    }

    @Override
    public boolean update(Mark mark) {
        String sql = "UPDATE marks SET score = ?, is_absent = ?, remarks = ? WHERE mark_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (mark.isAbsent() || mark.getScore() == null) {
                ps.setNull(1, Types.DOUBLE);
            } else {
                ps.setDouble(1, mark.getScore());
            }
            ps.setBoolean(2, mark.isAbsent());
            ps.setString(3, mark.getRemarks());
            ps.setInt(4, mark.getMarkId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error updating mark ID " + mark.getMarkId() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM marks WHERE mark_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error deleting mark ID " + id + ": " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteByStudentAndSubject(int studentId, int subjectId) {
        String sql = "DELETE FROM marks WHERE student_id = ? AND subject_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.setInt(2, subjectId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error deleting mark for student " + studentId + " & subject " + subjectId + ": " + e.getMessage(), e);
        }
    }

    @Override
    public List<Mark> findAll() {
        String sql = "SELECT mark_id, student_id, subject_id, score, is_absent, remarks FROM marks";
        List<Mark> list = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapRowToMark(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error retrieving all marks: " + e.getMessage(), e);
        }
    }

    @Override
    public Map<Integer, Map<Integer, Mark>> findAllMarksMatrix() {
        Map<Integer, Map<Integer, Mark>> matrix = new HashMap<>();
        String sql = "SELECT mark_id, student_id, subject_id, score, is_absent, remarks FROM marks";
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Mark m = mapRowToMark(rs);
                matrix.computeIfAbsent(m.getStudentId(), k -> new HashMap<>()).put(m.getSubjectId(), m);
            }
            return matrix;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error building marks matrix: " + e.getMessage(), e);
        }
    }

    @Override
    public long count() {
        String sql = "SELECT COUNT(*) FROM marks";
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            return rs.next() ? rs.getLong(1) : 0L;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error counting marks: " + e.getMessage(), e);
        }
    }

    @Override
    public <S extends Mark> List<S> saveAll(Iterable<S> entities) {
        List<S> list = new ArrayList<>();
        entities.forEach(list::add);
        batchSaveOrUpdate((List<Mark>) list);
        return list;
    }

    private void bindMarkParameters(PreparedStatement ps, Mark mark) throws SQLException {
        ps.setInt(1, mark.getStudentId());
        ps.setInt(2, mark.getSubjectId());
        if (mark.isAbsent() || mark.getScore() == null) {
            ps.setNull(3, Types.DOUBLE);
        } else {
            ps.setDouble(3, mark.getScore());
        }
        ps.setBoolean(4, mark.isAbsent());
        ps.setString(5, mark.getRemarks());
    }

    private Mark mapRowToMark(ResultSet rs) throws SQLException {
        Mark m = new Mark();
        m.setMarkId(rs.getInt("mark_id"));
        m.setStudentId(rs.getInt("student_id"));
        m.setSubjectId(rs.getInt("subject_id"));
        double score = rs.getDouble("score");
        if (rs.wasNull()) {
            m.setScore(null);
        } else {
            m.setScore(score);
        }
        m.setAbsent(rs.getBoolean("is_absent"));
        m.setRemarks(rs.getString("remarks"));
        return m;
    }
}
