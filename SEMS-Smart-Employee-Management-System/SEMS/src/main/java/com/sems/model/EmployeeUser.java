package com.sems.model;

/** Concrete User subtype for a regular employee with self-service access only. */
public class EmployeeUser extends User {

    private final int linkedEmployeeId;

    public EmployeeUser(int userId, String username, String passwordHash, boolean active, int linkedEmployeeId) {
        super(userId, username, passwordHash, Role.EMPLOYEE, active);
        this.linkedEmployeeId = linkedEmployeeId;
    }

    public int getLinkedEmployeeId() {
        return linkedEmployeeId;
    }

    @Override
    public String getDashboardTitle() {
        return "My Workspace";
    }

    @Override
    public String getPermissionSummary() {
        return "Self-service access: view profile, mark attendance, apply for leave, view payslips.";
    }
}
