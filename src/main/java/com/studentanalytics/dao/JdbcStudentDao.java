package com.studentanalytics.dao;

import com.studentanalytics.database.DatabaseManager;
import com.studentanalytics.exception.DatabaseOperationException;
import com.studentanalytics.model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of StudentDao.
 * Demonstrates:
 * - PreparedStatement with parameterized SQL (? placeholders).
 * - Generated keys retrieval (Statement.RETURN_GENERATED_KEYS).
 * - ResultSet traversal and typed mapping (getInt, getString).
 * - try-with-resources exception-safe connection and statement handling.
 */
public class JdbcStudentDao implements StudentDao {

    private final DatabaseManager dbManager;

    public JdbcStudentDao() {
        this(DatabaseManager.getInstance());
    }

    public JdbcStudentDao(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    @Override
    public Student save(Student student) {
        String sql = "INSERT INTO students (roll_number, name, course, section, email) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, student.getRollNumber());
            ps.setString(2, student.getName());
            ps.setString(3, student.getCourse());
            ps.setString(4, student.getSection());
            ps.setString(5, student.getEmail());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        student.setStudentId(rs.getInt(1));
                    }
                }
            }
            return student;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error saving student " + student.getRollNumber() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Student> findById(Integer id) {
        String sql = "SELECT student_id, roll_number, name, course, section, email FROM students WHERE student_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToStudent(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error finding student by ID " + id + ": " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Student> findByRollNumber(String rollNumber) {
        String sql = "SELECT student_id, roll_number, name, course, section, email FROM students WHERE LOWER(roll_number) = LOWER(?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rollNumber != null ? rollNumber.trim() : "");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToStudent(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error finding student by roll number " + rollNumber + ": " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existsByRollNumber(String rollNumber) {
        String sql = "SELECT COUNT(*) FROM students WHERE LOWER(roll_number) = LOWER(?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rollNumber != null ? rollNumber.trim() : "");
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error checking roll number existence: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existsByRollNumberExceptId(String rollNumber, int studentId) {
        String sql = "SELECT COUNT(*) FROM students WHERE LOWER(roll_number) = LOWER(?) AND student_id <> ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rollNumber != null ? rollNumber.trim() : "");
            ps.setInt(2, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error checking roll number collision: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Student> findAll() {
        String sql = "SELECT student_id, roll_number, name, course, section, email FROM students ORDER BY roll_number ASC";
        List<Student> list = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapRowToStudent(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error retrieving all students: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Student> findBySection(String section) {
        String sql = "SELECT student_id, roll_number, name, course, section, email FROM students WHERE UPPER(section) = UPPER(?) ORDER BY roll_number ASC";
        List<Student> list = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, section != null ? section.trim() : "");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToStudent(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error retrieving students by section: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Student> search(String keyword) {
        String sql = "SELECT student_id, roll_number, name, course, section, email FROM students " +
                     "WHERE LOWER(roll_number) LIKE ? OR LOWER(name) LIKE ? OR LOWER(course) LIKE ? OR LOWER(section) LIKE ? " +
                     "ORDER BY roll_number ASC";
        List<Student> list = new ArrayList<>();
        String pattern = "%" + (keyword != null ? keyword.trim().toLowerCase() : "") + "%";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToStudent(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error searching students with keyword '" + keyword + "': " + e.getMessage(), e);
        }
    }

    @Override
    public boolean update(Student student) {
        String sql = "UPDATE students SET roll_number = ?, name = ?, course = ?, section = ?, email = ? WHERE student_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, student.getRollNumber());
            ps.setString(2, student.getName());
            ps.setString(3, student.getCourse());
            ps.setString(4, student.getSection());
            ps.setString(5, student.getEmail());
            ps.setInt(6, student.getStudentId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error updating student ID " + student.getStudentId() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM students WHERE student_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error deleting student ID " + id + ": " + e.getMessage(), e);
        }
    }

    @Override
    public long count() {
        String sql = "SELECT COUNT(*) FROM students";
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            return rs.next() ? rs.getLong(1) : 0L;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error counting students: " + e.getMessage(), e);
        }
    }

    @Override
    public <S extends Student> List<S> saveAll(Iterable<S> entities) {
        List<S> saved = new ArrayList<>();
        dbManager.executeInTransaction(conn -> {
            String sql = "INSERT INTO students (roll_number, name, course, section, email) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                for (S s : entities) {
                    ps.setString(1, s.getRollNumber());
                    ps.setString(2, s.getName());
                    ps.setString(3, s.getCourse());
                    ps.setString(4, s.getSection());
                    ps.setString(5, s.getEmail());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            s.setStudentId(rs.getInt(1));
                        }
                    }
                    saved.add(s);
                }
            }
            return saved;
        });
        return saved;
    }

    private Student mapRowToStudent(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setStudentId(rs.getInt("student_id"));
        s.setRollNumber(rs.getString("roll_number"));
        s.setName(rs.getString("name"));
        s.setCourse(rs.getString("course"));
        s.setSection(rs.getString("section"));
        s.setEmail(rs.getString("email"));
        return s;
    }
}
