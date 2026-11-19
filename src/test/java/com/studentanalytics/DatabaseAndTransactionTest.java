package com.studentanalytics;

import com.studentanalytics.database.DatabaseManager;
import com.studentanalytics.exception.DatabaseOperationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Database, JDBC & Transaction Tests")
class DatabaseAndTransactionTest {

    private DatabaseManager dbManager;

    @BeforeEach
    void setUp() {
        dbManager = DatabaseManager.getInstance();
        dbManager.initializeDatabase();
    }

    @Test
    @DisplayName("Should successfully connect and inspect DatabaseMetaData")
    void testDatabaseMetaData() {
        Map<String, Object> meta = dbManager.getDatabaseMetaDataDetails();
        assertNotNull(meta);
        assertTrue(meta.containsKey("Database Product Name"));
        assertTrue(meta.containsKey("Driver Name"));
        assertTrue(meta.containsKey("Tables"));

        @SuppressWarnings("unchecked")
        List<String> tables = (List<String>) meta.get("Tables");
        assertNotNull(tables);
        assertTrue(tables.stream().anyMatch(t -> t.equalsIgnoreCase("STUDENTS")));
        assertTrue(tables.stream().anyMatch(t -> t.equalsIgnoreCase("SUBJECTS")));
        assertTrue(tables.stream().anyMatch(t -> t.equalsIgnoreCase("MARKS")));
    }

    @Test
    @DisplayName("Should query and inspect ResultSetMetaData columns")
    void testResultSetMetaData() {
        List<Map<String, String>> cols = dbManager.inspectQueryMetaData("SELECT * FROM students");
        assertNotNull(cols);
        assertFalse(cols.isEmpty());

        boolean hasRollCol = cols.stream().anyMatch(c -> "ROLL_NUMBER".equalsIgnoreCase(c.get("Column Name")));
        assertTrue(hasRollCol);
    }

    @Test
    @DisplayName("Should rollback database transaction when an exception occurs inside transaction block")
    void testTransactionRollback() {
        String testRoll1 = "TX_STU_1_" + System.currentTimeMillis();
        String testRoll2 = "TX_STU_2_" + System.currentTimeMillis();

        assertThrows(DatabaseOperationException.class, () -> {
            dbManager.executeInTransaction(conn -> {
                // Step 1: Insert student 1
                try (PreparedStatement ps1 = conn.prepareStatement(
                        "INSERT INTO students (roll_number, name, course, section, email) VALUES (?, ?, ?, ?, ?)")) {
                    ps1.setString(1, testRoll1);
                    ps1.setString(2, "Tx Student 1");
                    ps1.setString(3, "CSE");
                    ps1.setString(4, "A");
                    ps1.setString(5, "tx1@test.com");
                    ps1.executeUpdate();
                }

                // Step 2: Simulate failure by inserting duplicate roll number
                try (PreparedStatement ps2 = conn.prepareStatement(
                        "INSERT INTO students (roll_number, name, course, section, email) VALUES (?, ?, ?, ?, ?)")) {
                    ps2.setString(1, testRoll1); // DUPLICATE KEY ERROR!
                    ps2.setString(2, "Tx Student 2");
                    ps2.setString(3, "CSE");
                    ps2.setString(4, "A");
                    ps2.setString(5, "tx2@test.com");
                    ps2.executeUpdate();
                }

                return null;
            });
        });

        // Verify that Step 1 was rolled back and does NOT exist in the database!
        try (Connection conn = dbManager.getConnection();
             PreparedStatement checkPs = conn.prepareStatement("SELECT COUNT(*) FROM students WHERE roll_number = ?")) {
            checkPs.setString(1, testRoll1);
            try (ResultSet rs = checkPs.executeQuery()) {
                assertTrue(rs.next());
                assertEquals(0, rs.getInt(1), "Step 1 record should have been rolled back!");
            }
        } catch (SQLException e) {
            fail("Database check failed: " + e.getMessage());
        }
    }
}
