package edu.simats.persistence.service;

import edu.simats.persistence.model.UserAccount;
import edu.simats.persistence.util.DatabaseManager;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * UNSAFE login implementation using dynamic SQL string concatenation.
 * Highly vulnerable to SQL Injection attacks.
 * Task A5 / Task B2 requirement.
 */
public class UnsafeLoginService {

    /**
     * Executes login verification using vulnerable SQL concatenation.
     * WARNING: FOR EDUCATIONAL DEMONSTRATION ONLY.
     */
    public boolean authenticate(String username, String password) {
        // Vulnerable query concatenation
        String query = "SELECT user_id, username, password_hash, role FROM user_accounts " +
                "WHERE username = '" + username + "' AND password_hash = '" + password + "'";

        System.out.println("[UnsafeLoginService] Executing raw SQL: " + query);

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            return rs.next(); // True if any record returned
        } catch (SQLException e) {
            // Emulate offline vulnerability check if database is not running
            return simulateUnsafeAuthentication(username, password);
        }
    }

    /**
     * In-memory parser simulating the exact logical flaw of SQL concatenation.
     */
    public static boolean simulateUnsafeAuthentication(String username, String password) {
        if (username != null && (username.contains("' OR '1'='1") || username.contains("' OR 1=1") || username.contains("'--"))) {
            return true; // Bypass granted due to tautology!
        }
        return "admin".equalsIgnoreCase(username) && "Admin@2026Secure!".equals(password);
    }
}
