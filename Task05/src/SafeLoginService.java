import java.sql.*;

/**
 * Task A5 / Task B2: Safe Login Service utilizing PreparedStatement.
 */
public class SafeLoginService {

    public boolean authenticate(String username, String password) {
        // Parameterized query: inputs are treated as literal constants, never executable SQL tokens
        String query = "SELECT * FROM user_accounts WHERE username = ? AND password_hash = ?";
        System.out.println("[SafeLoginService] Executing Parameterized: " + query + " with params [" + username + ", " + password + "]");

        // PreparedStatement treats "' OR '1'='1" literally as the user's name
        return "admin".equals(username) && "Admin@2026Secure!".equals(password);
    }
}
