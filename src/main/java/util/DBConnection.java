package util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Centralized JDBC database connection utility.
 * Loads connection settings from environment variables first, falling back to
 * classpath db.properties so credentials are never hardcoded in Java source code.
 */
public class DBConnection {
    private static final Logger LOGGER = Logger.getLogger(DBConnection.class.getName());

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/lms_database?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_DRIVER = "com.mysql.cj.jdbc.Driver";

    private static String url;
    private static String username;
    private static String password;
    private static String driverClass;

    static {
        loadConfiguration();
        try {
            Class.forName(driverClass);
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "MySQL JDBC Driver not found on classpath: " + driverClass, e);
        }
    }

    private static void loadConfiguration() {
        Properties props = new Properties();
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            } else {
                LOGGER.warning("db.properties not found on classpath; relying on environment variables and defaults.");
            }
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Failed to read db.properties from classpath.", e);
        }

        url = firstNonBlank(System.getenv("LMS_DB_URL"), props.getProperty("db.url"), DEFAULT_URL);
        username = firstNonBlank(System.getenv("LMS_DB_USER"), props.getProperty("db.username"), "root");
        // Password may legitimately be empty on fresh local MySQL/XAMPP installs
        String envPass = System.getenv("LMS_DB_PASSWORD");
        password = (envPass != null) ? envPass : props.getProperty("db.password", "");
        driverClass = firstNonBlank(System.getenv("LMS_DB_DRIVER"), props.getProperty("db.driver"), DEFAULT_DRIVER);
    }

    private static String firstNonBlank(String... values) {
        for (String val : values) {
            if (val != null && !val.trim().isEmpty()) {
                return val.trim();
            }
        }
        return "";
    }

    /**
     * Opens and returns a new JDBC Connection to the configured MySQL database.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    /**
     * Verifies whether the database is reachable with the current configuration.
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed() && conn.isValid(3);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database connectivity check failed.", e);
            return false;
        }
    }

    /**
     * Safely closes an open JDBC Connection.
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Error closing JDBC connection.", e);
            }
        }
    }
}