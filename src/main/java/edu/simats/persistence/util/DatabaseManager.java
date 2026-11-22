package edu.simats.persistence.util;

import edu.simats.persistence.exception.PersistenceException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Enterprise Database Connection Manager.
 * Connects to MySQL 8 with driver discovery, and detects availability.
 */
public final class DatabaseManager {

    private static boolean driverLoaded = false;

    private DatabaseManager() {
    }

    static {
        try {
            Class.forName(DatabaseConfig.getDriver());
            driverLoaded = true;
        } catch (ClassNotFoundException e) {
            // Driver not in classpath; DriverManager service-loader will still be attempted
            driverLoaded = false;
        }
    }

    /**
     * Obtains a standard live JDBC Connection to the configured database.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                DatabaseConfig.getUrl(),
                DatabaseConfig.getUser(),
                DatabaseConfig.getPassword()
        );
    }

    /**
     * Checks if the target database is reachable.
     */
    public static boolean isDatabaseReachable() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Closes a connection safely without throwing checked exceptions.
     */
    public static void closeQuietly(AutoCloseable closeable) {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (Exception ignored) {
            }
        }
    }
}
