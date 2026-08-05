package com.sems.dao;

import com.sems.model.Attendance;
import com.sems.model.AttendanceStatus;
import com.sems.util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {

    private static final String BASE_SELECT =
            "SELECT a.attendance_id, a.employee_id, e.name AS employee_name, a.date, a.status " +
            "FROM attendance a JOIN employees e ON a.employee_id = e.employee_id ";

    /** Insert if no record exists yet for that employee+date, otherwise update the status (upsert). */
    public void markAttendance(int employeeId, LocalDate date, AttendanceStatus status) throws SQLException {
        String upsert = "INSERT INTO attendance (employee_id, date, status) VALUES (?, ?, ?) " +
                "ON CONFLICT(employee_id, date) DO UPDATE SET status = excluded.status";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(upsert)) {
            ps.setInt(1, employeeId);
            ps.setString(2, date.toString());
            ps.setString(3, status.name());
            ps.executeUpdate();
        }
    }

    public List<Attendance> findByDate(LocalDate date) throws SQLException {
        List<Attendance> result = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(
                BASE_SELECT + "WHERE a.date = ? ORDER BY e.name")) {
            ps.setString(1, date.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }
        return result;
    }

    public List<Attendance> findByEmployee(int employeeId) throws SQLException {
        List<Attendance> result = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(
                BASE_SELECT + "WHERE a.employee_id = ? ORDER BY a.date DESC")) {
            ps.setInt(1, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }
        return result;
    }

    public List<Attendance> findByMonth(int year, int month) throws SQLException {
        List<Attendance> result = new ArrayList<>();
        String prefix = String.format("%04d-%02d", year, month);
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(
                BASE_SELECT + "WHERE a.date LIKE ? ORDER BY e.name, a.date")) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }
        return result;
    }

    /** Percentage of PRESENT + WORK_FROM_HOME records out of all records marked today. */
    public double todaysAttendancePercentage() throws SQLException {
        String sql = "SELECT " +
                "SUM(CASE WHEN status IN ('PRESENT','WORK_FROM_HOME') THEN 1 ELSE 0 END) AS present_cnt, " +
                "COUNT(*) AS total_cnt FROM attendance WHERE date = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, LocalDate.now().toString());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                int total = rs.getInt("total_cnt");
                if (total == 0) {
                    return 0.0;
                }
                return (rs.getInt("present_cnt") * 100.0) / total;
            }
        }
    }

    private Attendance mapRow(ResultSet rs) throws SQLException {
        Attendance att = new Attendance(
                rs.getInt("attendance_id"),
                rs.getInt("employee_id"),
                LocalDate.parse(rs.getString("date")),
                AttendanceStatus.valueOf(rs.getString("status"))
        );
        att.setEmployeeName(rs.getString("employee_name"));
        return att;
    }
}
