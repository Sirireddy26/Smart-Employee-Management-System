package com.sems.dao;

import com.sems.model.Payroll;
import com.sems.util.DBConnection;

import java.sql.*;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class PayrollDAO {

    private static final String BASE_SELECT =
            "SELECT p.payroll_id, p.employee_id, e.name AS employee_name, p.pay_period, " +
            "p.basic_salary, p.allowances, p.bonus, p.tax, p.provident_fund, p.net_salary " +
            "FROM payroll p JOIN employees e ON p.employee_id = e.employee_id ";

    public int insertOrReplace(Payroll payroll) throws SQLException {
        String sql = "INSERT INTO payroll (employee_id, pay_period, basic_salary, allowances, bonus, tax, " +
                "provident_fund, net_salary) VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON CONFLICT(employee_id, pay_period) DO UPDATE SET " +
                "basic_salary=excluded.basic_salary, allowances=excluded.allowances, bonus=excluded.bonus, " +
                "tax=excluded.tax, provident_fund=excluded.provident_fund, net_salary=excluded.net_salary";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, payroll.getEmployeeId());
            ps.setString(2, payroll.getPayPeriod().toString());
            ps.setDouble(3, payroll.getBasicSalary());
            ps.setDouble(4, payroll.getAllowances());
            ps.setDouble(5, payroll.getBonus());
            ps.setDouble(6, payroll.getTax());
            ps.setDouble(7, payroll.getProvidentFund());
            ps.setDouble(8, payroll.getNetSalary());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public List<Payroll> findByPeriod(YearMonth period) throws SQLException {
        List<Payroll> result = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(
                BASE_SELECT + "WHERE p.pay_period = ? ORDER BY e.name")) {
            ps.setString(1, period.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }
        return result;
    }

    public List<Payroll> findByEmployee(int employeeId) throws SQLException {
        List<Payroll> result = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(
                BASE_SELECT + "WHERE p.employee_id = ? ORDER BY p.pay_period DESC")) {
            ps.setInt(1, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }
        return result;
    }

    private Payroll mapRow(ResultSet rs) throws SQLException {
        Payroll p = new Payroll(
                rs.getInt("payroll_id"),
                rs.getInt("employee_id"),
                YearMonth.parse(rs.getString("pay_period")),
                rs.getDouble("basic_salary"),
                rs.getDouble("allowances"),
                rs.getDouble("bonus"),
                rs.getDouble("tax"),
                rs.getDouble("provident_fund"),
                rs.getDouble("net_salary")
        );
        p.setEmployeeName(rs.getString("employee_name"));
        return p;
    }
}
