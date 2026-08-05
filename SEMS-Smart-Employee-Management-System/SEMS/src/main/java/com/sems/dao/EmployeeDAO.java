package com.sems.dao;

import com.sems.model.Employee;
import com.sems.model.EmployeeStatus;
import com.sems.util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {

    private static final String BASE_SELECT =
            "SELECT e.employee_id, e.name, e.email, e.phone, e.gender, e.department_id, " +
            "d.name AS department_name, e.designation, e.salary, e.joining_date, e.address, e.status " +
            "FROM employees e JOIN departments d ON e.department_id = d.department_id ";

    public List<Employee> findAll() throws SQLException {
        List<Employee> result = new ArrayList<>();
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(BASE_SELECT + "ORDER BY e.employee_id")) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public Employee findById(int id) throws SQLException {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(BASE_SELECT + "WHERE e.employee_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public boolean existsByEmail(String email, Integer excludingId) throws SQLException {
        String sql = "SELECT employee_id FROM employees WHERE lower(email) = lower(?)" +
                (excludingId != null ? " AND employee_id != ?" : "");
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, email);
            if (excludingId != null) {
                ps.setInt(2, excludingId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int insert(Employee emp) throws SQLException {
        String sql = "INSERT INTO employees (name, email, phone, gender, department_id, designation, " +
                "salary, joining_date, address, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindEmployee(ps, emp);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    public void update(Employee emp) throws SQLException {
        String sql = "UPDATE employees SET name=?, email=?, phone=?, gender=?, department_id=?, " +
                "designation=?, salary=?, joining_date=?, address=?, status=? WHERE employee_id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            bindEmployee(ps, emp);
            ps.setInt(11, emp.getEmployeeId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(
                "DELETE FROM employees WHERE employee_id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Employee> search(String keyword) throws SQLException {
        List<Employee> result = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE lower(e.name) LIKE ? OR lower(e.email) LIKE ? " +
                "OR lower(d.name) LIKE ? OR lower(e.designation) LIKE ? OR CAST(e.employee_id AS TEXT) LIKE ? " +
                "ORDER BY e.employee_id";
        String pattern = "%" + keyword.toLowerCase().trim() + "%";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            for (int i = 1; i <= 5; i++) {
                ps.setString(i, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }
        return result;
    }

    public int countAll() throws SQLException {
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) AS cnt FROM employees")) {
            rs.next();
            return rs.getInt("cnt");
        }
    }

    private void bindEmployee(PreparedStatement ps, Employee emp) throws SQLException {
        ps.setString(1, emp.getName());
        ps.setString(2, emp.getEmail());
        ps.setString(3, emp.getPhone());
        ps.setString(4, emp.getGender());
        ps.setInt(5, emp.getDepartmentId());
        ps.setString(6, emp.getDesignation());
        ps.setDouble(7, emp.getSalary());
        ps.setString(8, emp.getJoiningDate().toString());
        ps.setString(9, emp.getAddress());
        ps.setString(10, emp.getStatus().name());
    }

    private Employee mapRow(ResultSet rs) throws SQLException {
        Employee emp = new Employee(
                rs.getInt("employee_id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("gender"),
                rs.getInt("department_id"),
                rs.getString("designation"),
                rs.getDouble("salary"),
                LocalDate.parse(rs.getString("joining_date")),
                rs.getString("address"),
                EmployeeStatus.valueOf(rs.getString("status"))
        );
        emp.setDepartmentName(rs.getString("department_name"));
        return emp;
    }
}
