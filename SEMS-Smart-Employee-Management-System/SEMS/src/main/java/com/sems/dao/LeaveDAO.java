package com.sems.dao;

import com.sems.model.LeaveRequest;
import com.sems.model.LeaveStatus;
import com.sems.model.LeaveType;
import com.sems.util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LeaveDAO {

    private static final String BASE_SELECT =
            "SELECT l.leave_id, l.employee_id, e.name AS employee_name, l.leave_type, " +
            "l.from_date, l.to_date, l.reason, l.status " +
            "FROM leave_requests l JOIN employees e ON l.employee_id = e.employee_id ";

    public int insert(LeaveRequest leave) throws SQLException {
        String sql = "INSERT INTO leave_requests (employee_id, leave_type, from_date, to_date, reason, status) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, leave.getEmployeeId());
            ps.setString(2, leave.getLeaveType().name());
            ps.setString(3, leave.getFromDate().toString());
            ps.setString(4, leave.getToDate().toString());
            ps.setString(5, leave.getReason());
            ps.setString(6, leave.getStatus().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    public void updateStatus(int leaveId, LeaveStatus status) throws SQLException {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(
                "UPDATE leave_requests SET status = ? WHERE leave_id = ?")) {
            ps.setString(1, status.name());
            ps.setInt(2, leaveId);
            ps.executeUpdate();
        }
    }

    public List<LeaveRequest> findAll() throws SQLException {
        return runQuery(BASE_SELECT + "ORDER BY l.leave_id DESC", null);
    }

    public List<LeaveRequest> findByEmployee(int employeeId) throws SQLException {
        return runQuery(BASE_SELECT + "WHERE l.employee_id = ? ORDER BY l.leave_id DESC", employeeId);
    }

    public List<LeaveRequest> findPending() throws SQLException {
        List<LeaveRequest> result = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(
                BASE_SELECT + "WHERE l.status = 'PENDING' ORDER BY l.leave_id")) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }
        return result;
    }

    /** Total approved leave days taken this calendar year, used to compute remaining balance. */
    public int approvedDaysThisYear(int employeeId, LeaveType type) throws SQLException {
        String sql = "SELECT from_date, to_date FROM leave_requests " +
                "WHERE employee_id = ? AND leave_type = ? AND status = 'APPROVED' " +
                "AND substr(from_date, 1, 4) = ?";
        int totalDays = 0;
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            ps.setString(2, type.name());
            ps.setString(3, String.valueOf(LocalDate.now().getYear()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LocalDate from = LocalDate.parse(rs.getString("from_date"));
                    LocalDate to = LocalDate.parse(rs.getString("to_date"));
                    totalDays += java.time.temporal.ChronoUnit.DAYS.between(from, to) + 1;
                }
            }
        }
        return totalDays;
    }

    private List<LeaveRequest> runQuery(String sql, Integer employeeId) throws SQLException {
        List<LeaveRequest> result = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            if (employeeId != null) {
                ps.setInt(1, employeeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }
        return result;
    }

    private LeaveRequest mapRow(ResultSet rs) throws SQLException {
        LeaveRequest leave = new LeaveRequest(
                rs.getInt("leave_id"),
                rs.getInt("employee_id"),
                LeaveType.valueOf(rs.getString("leave_type")),
                LocalDate.parse(rs.getString("from_date")),
                LocalDate.parse(rs.getString("to_date")),
                rs.getString("reason"),
                LeaveStatus.valueOf(rs.getString("status"))
        );
        leave.setEmployeeName(rs.getString("employee_name"));
        return leave;
    }
}
