package com.sems.service;

import com.sems.dao.DepartmentDAO;
import com.sems.dao.EmployeeDAO;
import com.sems.model.Department;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Aggregates cross-module statistics for the admin dashboard's summary cards and charts. */
public class DashboardService {

    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final DepartmentDAO departmentDAO = new DepartmentDAO();
    private final AttendanceService attendanceService = new AttendanceService();
    private final LeaveService leaveService = new LeaveService();

    public int getTotalEmployees() throws SQLException {
        return employeeDAO.countAll();
    }

    public int getTotalDepartments() throws SQLException {
        return departmentDAO.findAll().size();
    }

    public double getTodaysAttendancePercentage() throws SQLException {
        return attendanceService.todaysAttendancePercentage();
    }

    public int getPendingLeaveCount() throws SQLException {
        return leaveService.getPending().size();
    }

    /** Employee headcount per department, useful for a simple bar chart. */
    public List<Object[]> getHeadcountByDepartment() throws SQLException {
        List<Object[]> result = new ArrayList<>();
        for (Department d : departmentDAO.findAll()) {
            int count = departmentDAO.countEmployeesInDepartment(d.getDepartmentId());
            result.add(new Object[]{d.getName(), count});
        }
        return result;
    }
}
