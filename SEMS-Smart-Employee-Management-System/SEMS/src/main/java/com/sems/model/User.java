package com.sems.model;

/**
 * Abstract base type representing any authenticated actor in the system.
 * Demonstrates OOP abstraction: concrete responsibilities (dashboard title,
 * permission summary) are pushed down to subclasses via method overriding.
 */
public abstract class User {

    protected int userId;
    protected String username;
    protected String passwordHash;
    protected Role role;
    protected boolean active;

    public User(int userId, String username, String passwordHash, Role role, boolean active) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.active = active;
    }

    /** Overridden by each concrete subtype to describe its landing dashboard. */
    public abstract String getDashboardTitle();

    /** Overridden by each concrete subtype to summarize what it may do. */
    public abstract String getPermissionSummary();

    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public boolean isActive() {
        return active;
    }

    @Override
    public String toString() {
        return username + " (" + role + ")";
    }
}
