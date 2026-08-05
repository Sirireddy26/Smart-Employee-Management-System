package com.sems.service;

import com.sems.model.*;
import com.sems.util.CSVExporter;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/** Builds CSV reports for each module. Called from the Reports panel in the UI. */
public class ReportService {

    private final EmployeeService employeeService = new EmployeeService();
    private final AttendanceService attendanceService = new AttendanceService();
    private final LeaveService leaveService = new LeaveService();
    private final PayrollService payrollService = new PayrollService();

    public void exportEmployeeReport(String filePath) throws SQLException, IOException {
        List<Employee> employees = employeeService.getAll();
        List<String[]> rows = new ArrayList<>();
        for (Employee e : employees) {
            rows.add(new String[]{
                    String.valueOf(e.getEmployeeId()), e.getName(), e.getEmail(), e.getPhone(),
                    e.getDepartmentName(), e.getDesignation(), String.valueOf(e.getSalary()),
                    e.getJoiningDate().toString(), e.getStatus().name()
            });
        }
        CSVExporter.export(filePath,
                new String[]{"ID", "Name", "Email", "Phone", "Department", "Designation", "Salary", "Joined", "Status"},
                rows);
    }

    public void exportAttendanceReport(String filePath, int year, int month) throws SQLException, IOException {
        List<Attendance> records = attendanceService.getMonthlyReport(year, month);
        List<String[]> rows = new ArrayList<>();
        for (Attendance a : records) {
            rows.add(new String[]{String.valueOf(a.getEmployeeId()), a.getEmployeeName(),
                    a.getDate().toString(), a.getStatus().name()});
        }
        CSVExporter.export(filePath, new String[]{"Employee ID", "Employee Name", "Date", "Status"}, rows);
    }

    public void exportLeaveReport(String filePath) throws SQLException, IOException {
        List<LeaveRequest> leaves = leaveService.getAll();
        List<String[]> rows = new ArrayList<>();
        for (LeaveRequest l : leaves) {
            rows.add(new String[]{String.valueOf(l.getLeaveId()), l.getEmployeeName(), l.getLeaveType().name(),
                    l.getFromDate().toString(), l.getToDate().toString(), String.valueOf(l.getDurationDays()),
                    l.getStatus().name()});
        }
        CSVExporter.export(filePath,
                new String[]{"Leave ID", "Employee", "Type", "From", "To", "Days", "Status"}, rows);
    }

    public void exportPayrollReport(String filePath, YearMonth period) throws SQLException, IOException {
        List<Payroll> payrolls = payrollService.getByPeriod(period);
        List<String[]> rows = new ArrayList<>();
        for (Payroll p : payrolls) {
            rows.add(new String[]{p.getEmployeeName(), p.getPayPeriod().toString(),
                    String.valueOf(p.getBasicSalary()), String.valueOf(p.getAllowances()),
                    String.valueOf(p.getBonus()), String.valueOf(p.getTax()),
                    String.valueOf(p.getProvidentFund()), String.valueOf(p.getNetSalary())});
        }
        CSVExporter.export(filePath,
                new String[]{"Employee", "Period", "Basic", "Allowances", "Bonus", "Tax", "PF", "Net Salary"}, rows);
    }

    public void exportDepartmentReport(String filePath) throws SQLException, IOException {
        DepartmentService departmentService = new DepartmentService();
        List<String[]> rows = new ArrayList<>();
        for (Department d : departmentService.getAll()) {
            rows.add(new String[]{String.valueOf(d.getDepartmentId()), d.getName(), d.getManager()});
        }
        CSVExporter.export(filePath, new String[]{"ID", "Name", "Manager"}, rows);
    }
}
