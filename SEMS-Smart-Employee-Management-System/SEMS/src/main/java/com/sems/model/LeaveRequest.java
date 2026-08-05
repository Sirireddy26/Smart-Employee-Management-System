package com.sems.model;

import java.time.LocalDate;

/** Named LeaveRequest (not "Leave") to avoid clashing with java.awt.* conventions and to read clearly in UI code. */
public class LeaveRequest {

    private int leaveId;
    private int employeeId;
    private String employeeName; // populated on read
    private LeaveType leaveType;
    private LocalDate fromDate;
    private LocalDate toDate;
    private String reason;
    private LeaveStatus status;

    public LeaveRequest(int leaveId, int employeeId, LeaveType leaveType,
                         LocalDate fromDate, LocalDate toDate, String reason, LeaveStatus status) {
        this.leaveId = leaveId;
        this.employeeId = employeeId;
        this.leaveType = leaveType;
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.reason = reason;
        this.status = status;
    }

    public long getDurationDays() {
        return java.time.temporal.ChronoUnit.DAYS.between(fromDate, toDate) + 1;
    }

    public int getLeaveId() {
        return leaveId;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public LeaveType getLeaveType() {
        return leaveType;
    }

    public LocalDate getFromDate() {
        return fromDate;
    }

    public LocalDate getToDate() {
        return toDate;
    }

    public String getReason() {
        return reason;
    }

    public LeaveStatus getStatus() {
        return status;
    }

    public void setStatus(LeaveStatus status) {
        this.status = status;
    }
}
