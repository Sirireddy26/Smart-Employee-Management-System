package com.sems.model;

import java.time.LocalDate;

public class Attendance {

    private int attendanceId;
    private int employeeId;
    private String employeeName; // populated on read for convenience
    private LocalDate date;
    private AttendanceStatus status;

    public Attendance(int attendanceId, int employeeId, LocalDate date, AttendanceStatus status) {
        this.attendanceId = attendanceId;
        this.employeeId = employeeId;
        this.date = date;
        this.status = status;
    }

    public int getAttendanceId() {
        return attendanceId;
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

    public LocalDate getDate() {
        return date;
    }

    public AttendanceStatus getStatus() {
        return status;
    }

    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }
}
