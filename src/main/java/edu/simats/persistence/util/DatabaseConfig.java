package edu.simats.persistence.util;

import java.io.InputStream;
import java.util.Properties;

/**
 * Configuration holder for database connectivity with environment variable overrides.
 */
public final class DatabaseConfig {

    private static final Properties properties = new Properties();

    static {
        try (InputStream in = DatabaseConfig.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                properties.load(in);
            }
        } catch (Exception e) {
            System.err.println("[WARN] Could not load db.properties, using built-in defaults: " + e.getMessage());
        }
    }

    public static String getDriver() {
        return getEnvOrProp("MYSQL_DRIVER", "db.driver", "com.mysql.cj.jdbc.Driver");
    }

    public static String getUrl() {
        String host = getEnv("MYSQL_HOST", "localhost");
        String port = getEnv("MYSQL_PORT", "3306");
        String db = getEnv("MYSQL_DB", "campus_bus_db");
        String defaultUrl = "jdbc:mysql://" + host + ":" + port + "/" + db +
                "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&rewriteBatchedStatements=true";
        return getEnvOrProp("MYSQL_URL", "db.url", defaultUrl);
    }

    public static String getUser() {
        return getEnvOrProp("MYSQL_USER", "db.user", "root");
    }

    public static String getPassword() {
        return getEnvOrProp("MYSQL_PASSWORD", "db.password", "root1234");
    }

    public static int getDefaultBatchSize() {
        String val = properties.getProperty("batch.default_size", "1000");
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            return 1000;
        }
    }

    private static String getEnv(String name, String fallback) {
        String env = System.getenv(name);
        return (env != null && !env.trim().isEmpty()) ? env.trim() : fallback;
    }

    private static String getEnvOrProp(String envName, String propName, String fallback) {
        String env = System.getenv(envName);
        if (env != null && !env.trim().isEmpty()) {
            return env.trim();
        }
        String prop = properties.getProperty(propName);
        if (prop != null && !prop.trim().isEmpty()) {
            return prop.trim();
        }
        return fallback;
    }
}
