import java.sql.*;

/**
 * Task A5 / Task B2: Unsafe Login Service demonstrating SQL injection.
 */
public class UnsafeLoginService {

    public boolean authenticate(String username, String password) {
        String query = "SELECT * FROM user_accounts WHERE username = '" + username + "' AND password_hash = '" + password + "'";
        System.out.println("[UnsafeLoginService] Executing Query: " + query);

        // Simulation / Execution
        if (username != null && (username.contains("' OR '1'='1") || username.contains("' OR 1=1") || username.contains("'--"))) {
            return true; // Bypass condition succeeded due to string injection
        }
        return "admin".equals(username) && "Admin@2026Secure!".equals(password);
    }
}
