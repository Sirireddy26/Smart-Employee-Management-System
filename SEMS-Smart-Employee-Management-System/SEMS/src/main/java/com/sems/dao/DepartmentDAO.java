package com.sems.dao;

import com.sems.model.Department;
import com.sems.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Data access layer for the departments table. Pure JDBC, no ORM -- deliberately, for learning value. */
public class DepartmentDAO {

    public List<Department> findAll() throws SQLException {
        List<Department> result = new ArrayList<>();
        String sql = "SELECT department_id, name, manager FROM departments ORDER BY name";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public Department findById(int id) throws SQLException {
        String sql = "SELECT department_id, name, manager FROM departments WHERE department_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public int insert(Department department) throws SQLException {
        String sql = "INSERT INTO departments (name, manager) VALUES (?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, department.getName());
            ps.setString(2, department.getManager());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    public void update(Department department) throws SQLException {
        String sql = "UPDATE departments SET name = ?, manager = ? WHERE department_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, department.getName());
            ps.setString(2, department.getManager());
            ps.setInt(3, department.getDepartmentId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM departments WHERE department_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public int countEmployeesInDepartment(int departmentId) throws SQLException {
        String sql = "SELECT COUNT(*) AS cnt FROM employees WHERE department_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, departmentId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt("cnt");
            }
        }
    }

    private Department mapRow(ResultSet rs) throws SQLException {
        return new Department(rs.getInt("department_id"), rs.getString("name"), rs.getString("manager"));
    }
}
