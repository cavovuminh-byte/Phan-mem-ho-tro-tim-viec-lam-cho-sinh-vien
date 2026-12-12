package model;

import java.time.LocalDateTime;

/**
 * Thực thể User ánh xạ bảng Users trong cơ sở dữ liệu.
 */
public class User {
    private int userId;
    private String username;
    private String passwordHash;
    private String role; // "ADMIN" hoặc "STUDENT"
    private boolean status; // true = hoạt động, false = bị khóa
    private LocalDateTime createdAt;

    public User() {
    }

    public User(int userId, String username, String passwordHash, String role, boolean status, LocalDateTime createdAt) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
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

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return username + " (" + role + ")";
    }
}
