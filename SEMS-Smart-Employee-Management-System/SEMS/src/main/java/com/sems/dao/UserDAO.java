package com.sems.dao;

import com.sems.model.*;
import com.sems.util.DBConnection;

import java.sql.*;

public class UserDAO {

    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT user_id, username, password_hash, role, linked_employee_id, active " +
                "FROM users WHERE lower(username) = lower(?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public void updatePassword(int userId, String newHash) throws SQLException {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(
                "UPDATE users SET password_hash = ? WHERE user_id = ?")) {
            ps.setString(1, newHash);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public int insert(String username, String passwordHash, Role role, Integer linkedEmployeeId) throws SQLException {
        String sql = "INSERT INTO users (username, password_hash, role, linked_employee_id, active) VALUES (?, ?, ?, ?, 1)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            ps.setString(3, role.name());
            if (linkedEmployeeId != null) {
                ps.setInt(4, linkedEmployeeId);
            } else {
                ps.setNull(4, Types.INTEGER);
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        Role role = Role.valueOf(rs.getString("role"));
        int userId = rs.getInt("user_id");
        String username = rs.getString("username");
        String hash = rs.getString("password_hash");
        boolean active = rs.getInt("active") == 1;

        if (role == Role.EMPLOYEE) {
            int linkedId = rs.getInt("linked_employee_id");
            return new EmployeeUser(userId, username, hash, active, linkedId);
        }
        return new AdminUser(userId, username, hash, role, active);
    }
}
