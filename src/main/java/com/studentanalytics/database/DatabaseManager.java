package com.studentanalytics.database;

import com.studentanalytics.exception.DatabaseOperationException;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.*;

/**
 * Core JDBC database connection and lifecycle manager.
 * Demonstrates:
 * - JDBC: DriverManager, Connection, Statement, PreparedStatement, ResultSet.
 * - Transactions: setAutoCommit(false), commit(), rollback(), savepoints.
 * - Metadata: DatabaseMetaData and ResultSetMetaData inspection.
 * - Resource Management: try-with-resources.
 * - Exception handling: SQLException translation, SQLState and ErrorCode extraction.
 */
public class DatabaseManager {

    private static volatile DatabaseManager instance;
    private final DatabaseConfig config;

    @FunctionalInterface
    public interface TransactionCallback<T> {
        T execute(Connection conn) throws SQLException;
    }

    private DatabaseManager() {
        this.config = new DatabaseConfig();
        loadDriver();
        initializeDatabase();
    }

    public static DatabaseManager getInstance() {
        if (instance == null) {
            synchronized (DatabaseManager.class) {
                if (instance == null) {
                    instance = new DatabaseManager();
                }
            }
        }
        return instance;
    }

    public DatabaseConfig getConfig() {
        return config;
    }

    private void loadDriver() {
        try {
            Class.forName(config.getDriverClassName());
        } catch (ClassNotFoundException e) {
            throw new DatabaseOperationException("JDBC Driver not found: " + config.getDriverClassName(), e);
        }
    }

    /**
     * Establishes a new JDBC connection.
     */
    public Connection getConnection() throws SQLException {
        loadDriver();
        return DriverManager.getConnection(config.getUrl(), config.getUser(), config.getPassword());
    }

    /**
     * Initializes the relational database schema using schema.sql.
     */
    public synchronized void initializeDatabase() {
        // Ensure data directory exists for H2
        java.io.File dataDir = new java.io.File("data");
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            // Read schema.sql from classpath or root
            String schemaSql = loadSchemaSql();
            if (schemaSql != null && !schemaSql.isBlank()) {
                // Strip SQL comments
                String cleaned = schemaSql.replaceAll("(?m)^\\s*--.*$", "");
                String[] statements = cleaned.split(";");
                for (String rawSql : statements) {
                    String trimmed = rawSql.trim();
                    if (!trimmed.isEmpty()) {
                        stmt.execute(trimmed);
                    }
                }
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to initialize database schema: " + e.getMessage(), e);
        }
    }

    private String loadSchemaSql() {
        // Try file first, then classpath
        java.io.File file = new java.io.File("schema.sql");
        if (file.exists()) {
            try {
                return java.nio.file.Files.readString(file.toPath());
            } catch (Exception ignored) {}
        }

        try (InputStream in = getClass().getClassLoader().getResourceAsStream("schema.sql")) {
            if (in != null) {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line).append("\n");
                    }
                    return sb.toString();
                }
            }
        } catch (Exception ignored) {}

        return "";
    }

    /**
     * Executes a unit of work within a database transaction.
     * Demonstrates:
     * - Disabling auto-commit
     * - Performing atomic multi-table operations
     * - Committing on success
     * - Rolling back on SQLException
     * - Proper resource cleanup with finally
     */
    public <T> T executeInTransaction(TransactionCallback<T> callback) {
        Connection conn = null;
        boolean originalAutoCommit = true;
        try {
            conn = getConnection();
            originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            T result = callback.execute(conn);

            conn.commit();
            return result;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    System.err.println("Rollback failed: " + rollbackEx.getMessage());
                }
            }
            throw new DatabaseOperationException("Transaction failed and was rolled back: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(originalAutoCommit);
                    conn.close();
                } catch (SQLException closeEx) {
                    System.err.println("Failed to close connection: " + closeEx.getMessage());
                }
            }
        }
    }

    /**
     * Switches the active database mode (H2 or MySQL) and re-initializes.
     */
    public synchronized boolean switchMode(DatabaseConfig.DatabaseMode mode) {
        DatabaseConfig.DatabaseMode oldMode = config.getCurrentMode();
        config.setCurrentMode(mode);
        try {
            loadDriver();
            try (Connection conn = getConnection()) {
                initializeDatabase();
                return true;
            }
        } catch (Exception e) {
            System.err.println("Could not switch to mode " + mode + ": " + e.getMessage());
            config.setCurrentMode(oldMode);
            return false;
        }
    }

    /**
     * Inspects DatabaseMetaData.
     * Demonstrates:
     * - DatabaseMetaData API: product name, product version, driver details, table catalogs.
     */
    public Map<String, Object> getDatabaseMetaDataDetails() {
        Map<String, Object> details = new LinkedHashMap<>();
        try (Connection conn = getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();
            details.put("Database Product Name", meta.getDatabaseProductName());
            details.put("Database Product Version", meta.getDatabaseProductVersion());
            details.put("Driver Name", meta.getDriverName());
            details.put("Driver Version", meta.getDriverVersion());
            details.put("JDBC Major/Minor Version", meta.getJDBCMajorVersion() + "." + meta.getJDBCMinorVersion());
            details.put("URL", meta.getURL());
            details.put("User Name", meta.getUserName());
            details.put("Read Only", conn.isReadOnly() ? "Yes" : "No");
            details.put("Active Mode", config.getCurrentMode().getDisplayName());

            // List tables
            List<String> tables = new ArrayList<>();
            try (ResultSet rs = meta.getTables(null, null, "%", new String[]{"TABLE"})) {
                while (rs.next()) {
                    tables.add(rs.getString("TABLE_NAME"));
                }
            }
            details.put("Tables", tables);

        } catch (SQLException e) {
            details.put("Error", e.getMessage());
        }
        return details;
    }

    /**
     * Inspects ResultSetMetaData for a given query.
     * Demonstrates:
     * - ResultSetMetaData API: column count, column names, column types, precision.
     */
    public List<Map<String, String>> inspectQueryMetaData(String sql) {
        List<Map<String, String>> columns = new ArrayList<>();
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            ResultSetMetaData rsmd = rs.getMetaData();
            int columnCount = rsmd.getColumnCount();

            for (int i = 1; i <= columnCount; i++) {
                Map<String, String> col = new LinkedHashMap<>();
                col.put("Index", String.valueOf(i));
                col.put("Column Name", rsmd.getColumnName(i));
                col.put("Label", rsmd.getColumnLabel(i));
                col.put("Type Name", rsmd.getColumnTypeName(i));
                col.put("Java SQL Type", String.valueOf(rsmd.getColumnType(i)));
                col.put("Nullable", rsmd.isNullable(i) == ResultSetMetaData.columnNullable ? "YES" : "NO");
                col.put("Precision/Display Size", String.valueOf(rsmd.getColumnDisplaySize(i)));
                columns.add(col);
            }
        } catch (SQLException e) {
            Map<String, String> err = new HashMap<>();
            err.put("Error", e.getMessage());
            columns.add(err);
        }
        return columns;
    }
}
