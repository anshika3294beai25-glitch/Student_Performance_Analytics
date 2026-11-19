package com.studentanalytics.exception;

/**
 * Unchecked exception wrapping low-level SQLExceptions.
 * Demonstrates:
 * - Exception translation / wrapping.
 * - Hiding JDBC implementation details from UI layer while preserving root cause.
 */
public class DatabaseOperationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String sqlState;
    private final int errorCode;

    public DatabaseOperationException(String message, Throwable cause) {
        super(message, cause);
        if (cause instanceof java.sql.SQLException sqlEx) {
            this.sqlState = sqlEx.getSQLState();
            this.errorCode = sqlEx.getErrorCode();
        } else {
            this.sqlState = null;
            this.errorCode = 0;
        }
    }

    public DatabaseOperationException(String message) {
        super(message);
        this.sqlState = null;
        this.errorCode = 0;
    }

    public String getSqlState() {
        return sqlState;
    }

    public int getErrorCode() {
        return errorCode;
    }
}
