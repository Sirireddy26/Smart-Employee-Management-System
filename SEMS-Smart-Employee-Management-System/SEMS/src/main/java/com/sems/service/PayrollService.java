package com.sems.service;

import com.sems.dao.PayrollDAO;
import com.sems.model.Employee;
import com.sems.model.Payroll;
import com.sems.util.AuditLogger;

import java.sql.SQLException;
import java.time.YearMonth;
import java.util.List;

/**
 * Encapsulates the salary calculation formula so it lives in exactly one
 * place. The rates below are simplified but realistic:
 *   Allowances (HRA + other) = 30% of basic salary
 *   Provident Fund           = 12% of basic salary
 *   Income Tax               = slab-based on annualized basic salary
 *   Net Salary                = basic + allowances + bonus - tax - PF
 */
public class PayrollService {

    private static final double ALLOWANCE_RATE = 0.30;
    private static final double PF_RATE = 0.12;

    private final PayrollDAO payrollDAO = new PayrollDAO();

    public Payroll generatePayslip(Employee employee, YearMonth period, double bonus, String actor) throws SQLException {
        double basic = employee.getSalary();
        double allowances = round(basic * ALLOWANCE_RATE);
        double pf = round(basic * PF_RATE);
        double tax = round(calculateMonthlyTax(basic));
        double net = round(basic + allowances + bonus - tax - pf);

        Payroll payroll = new Payroll(0, employee.getEmployeeId(), period, basic, allowances, bonus, tax, pf, net);
        payrollDAO.insertOrReplace(payroll);
        AuditLogger.log(actor, "PAYSLIP_GENERATED",
                "EmpID=" + employee.getEmployeeId() + " Period=" + period + " Net=" + net);
        return payroll;
    }

    public List<Payroll> getByPeriod(YearMonth period) throws SQLException {
        return payrollDAO.findByPeriod(period);
    }

    public List<Payroll> getByEmployee(int employeeId) throws SQLException {
        return payrollDAO.findByEmployee(employeeId);
    }

    /** Simplified progressive monthly tax slab, based on an annualized view of the basic salary. */
    private double calculateMonthlyTax(double monthlyBasic) {
        double annual = monthlyBasic * 12;
        double annualTax;
        if (annual <= 300000) {
            annualTax = 0;
        } else if (annual <= 600000) {
            annualTax = (annual - 300000) * 0.05;
        } else if (annual <= 900000) {
            annualTax = 15000 + (annual - 600000) * 0.10;
        } else if (annual <= 1200000) {
            annualTax = 45000 + (annual - 900000) * 0.15;
        } else {
            annualTax = 90000 + (annual - 1200000) * 0.20;
        }
        return annualTax / 12.0;
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
