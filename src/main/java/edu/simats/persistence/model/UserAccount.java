package edu.simats.persistence.model;

import java.io.Serializable;

/**
 * Account entity used for SQL injection vulnerability demonstrations.
 */
public class UserAccount implements Serializable {
    private static final long serialVersionUID = 4001L;

    private String userId;
    private String username;
    private String passwordHash;
    private String role;

    public UserAccount() {
    }

    public UserAccount(String userId, String username, String passwordHash, String role) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return String.format("UserAccount[ID=%s, Username='%s', Role='%s']", userId, username, role);
    }
}
