package com.studentanalytics.database;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Loads and manages application and database configuration.
 * Supports switching between Embedded H2 Demo Mode and external MySQL Server.
 */
public class DatabaseConfig {

    public enum DatabaseMode {
        H2("Embedded H2 Demo Database (Zero-Config)"),
        MYSQL("MySQL Server");

        private final String displayName;

        DatabaseMode(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    private final Properties properties = new Properties();
    private DatabaseMode currentMode = DatabaseMode.H2;

    public DatabaseConfig() {
        loadProperties();
    }

    private void loadProperties() {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("application.properties")) {
            if (in != null) {
                properties.load(in);
                String modeStr = properties.getProperty("db.mode", "h2").trim().toLowerCase();
                if ("mysql".equals(modeStr)) {
                    currentMode = DatabaseMode.MYSQL;
                } else {
                    currentMode = DatabaseMode.H2;
                }
            } else {
                System.err.println("application.properties not found on classpath, using defaults.");
                setDefaultProperties();
            }
        } catch (IOException e) {
            System.err.println("Failed to load application.properties: " + e.getMessage());
            setDefaultProperties();
        }
    }

    private void setDefaultProperties() {
        properties.setProperty("db.mode", "h2");
        properties.setProperty("h2.driver", "org.h2.Driver");
        properties.setProperty("h2.url", "jdbc:h2:./data/studentanalytics;MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_UPPER=FALSE");
        properties.setProperty("h2.user", "sa");
        properties.setProperty("h2.password", "");

        properties.setProperty("mysql.driver", "com.mysql.cj.jdbc.Driver");
        properties.setProperty("mysql.url", "jdbc:mysql://localhost:3306/student_analytics_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&createDatabaseIfNotExist=true");
        properties.setProperty("mysql.user", "root");
        properties.setProperty("mysql.password", "");
    }

    public DatabaseMode getCurrentMode() {
        return currentMode;
    }

    public void setCurrentMode(DatabaseMode mode) {
        if (mode != null) {
            this.currentMode = mode;
        }
    }

    public String getDriverClassName() {
        return currentMode == DatabaseMode.MYSQL
                ? properties.getProperty("mysql.driver", "com.mysql.cj.jdbc.Driver")
                : properties.getProperty("h2.driver", "org.h2.Driver");
    }

    public String getUrl() {
        return currentMode == DatabaseMode.MYSQL
                ? properties.getProperty("mysql.url")
                : properties.getProperty("h2.url");
    }

    public String getUser() {
        return currentMode == DatabaseMode.MYSQL
                ? properties.getProperty("mysql.user", "root")
                : properties.getProperty("h2.user", "sa");
    }

    public String getPassword() {
        return currentMode == DatabaseMode.MYSQL
                ? properties.getProperty("mysql.password", "")
                : properties.getProperty("h2.password", "");
    }

    public void setMySqlConfig(String host, int port, String dbName, String user, String password) {
        String url = String.format("jdbc:mysql://%s:%d/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&createDatabaseIfNotExist=true",
                host, port, dbName);
        properties.setProperty("mysql.url", url);
        properties.setProperty("mysql.user", user);
        properties.setProperty("mysql.password", password);
    }

    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }
}
