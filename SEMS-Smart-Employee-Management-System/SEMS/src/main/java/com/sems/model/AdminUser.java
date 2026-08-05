package com.sems.model;

/** Concrete User subtype for Administrators / HR staff with full system access. */
public class AdminUser extends User {

    public AdminUser(int userId, String username, String passwordHash, Role role, boolean active) {
        super(userId, username, passwordHash, role, active);
    }

    @Override
    public String getDashboardTitle() {
        return role == Role.ADMIN ? "Administrator Control Center" : "HR Operations Dashboard";
    }

    @Override
    public String getPermissionSummary() {
        return "Full access: employees, departments, attendance, leave approval, payroll, reports.";
    }
}
