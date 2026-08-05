package com.sems.model;

import java.time.YearMonth;

public class Payroll {

    private int payrollId;
    private int employeeId;
    private String employeeName; // populated on read
    private YearMonth payPeriod;
    private double basicSalary;
    private double allowances;
    private double bonus;
    private double tax;
    private double providentFund;
    private double netSalary;

    public Payroll(int payrollId, int employeeId, YearMonth payPeriod, double basicSalary,
                    double allowances, double bonus, double tax, double providentFund, double netSalary) {
        this.payrollId = payrollId;
        this.employeeId = employeeId;
        this.payPeriod = payPeriod;
        this.basicSalary = basicSalary;
        this.allowances = allowances;
        this.bonus = bonus;
        this.tax = tax;
        this.providentFund = providentFund;
        this.netSalary = netSalary;
    }

    public int getPayrollId() {
        return payrollId;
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

    public YearMonth getPayPeriod() {
        return payPeriod;
    }

    public double getBasicSalary() {
        return basicSalary;
    }

    public double getAllowances() {
        return allowances;
    }

    public double getBonus() {
        return bonus;
    }

    public double getTax() {
        return tax;
    }

    public double getProvidentFund() {
        return providentFund;
    }

    public double getNetSalary() {
        return netSalary;
    }
}
