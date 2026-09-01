package com.caliper.risk.auth.model;

public class AppUser {

    private final Long userId;
    private final String email;
    private final String passwordHash;
    private final String role;
    private final boolean active;

    public AppUser(
            Long userId,
            String email,
            String passwordHash,
            String role,
            boolean active
    ) {
        this.userId = userId;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.active = active;
    }

    public Long getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getRole() {
        return role;
    }

    public boolean isActive() {
        return active;
    }
}