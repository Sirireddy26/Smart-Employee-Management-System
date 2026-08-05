package com.sems.service;

import com.sems.dao.AttendanceDAO;
import com.sems.model.Attendance;
import com.sems.model.AttendanceStatus;
import com.sems.util.AuditLogger;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class AttendanceService {

    private final AttendanceDAO attendanceDAO = new AttendanceDAO();

    public void mark(int employeeId, LocalDate date, AttendanceStatus status, String actor) throws SQLException {
        attendanceDAO.markAttendance(employeeId, date, status);
        AuditLogger.log(actor, "ATTENDANCE_MARKED", "EmpID=" + employeeId + " Date=" + date + " Status=" + status);
    }

    public List<Attendance> getForDate(LocalDate date) throws SQLException {
        return attendanceDAO.findByDate(date);
    }

    public List<Attendance> getForEmployee(int employeeId) throws SQLException {
        return attendanceDAO.findByEmployee(employeeId);
    }

    public List<Attendance> getMonthlyReport(int year, int month) throws SQLException {
        return attendanceDAO.findByMonth(year, month);
    }

    public double todaysAttendancePercentage() throws SQLException {
        return attendanceDAO.todaysAttendancePercentage();
    }
}
