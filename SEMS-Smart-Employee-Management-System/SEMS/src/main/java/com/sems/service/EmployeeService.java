package com.sems.service;

import com.sems.dao.EmployeeDAO;
import com.sems.exception.DuplicateRecordException;
import com.sems.exception.InvalidDataException;
import com.sems.model.Employee;
import com.sems.util.AuditLogger;

import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;

/**
 * Business rules layer sitting between the UI and the EmployeeDAO.
 * All validation and duplicate-checking happens here so the UI stays "dumb".
 */
public class EmployeeService {

    private final EmployeeDAO employeeDAO = new EmployeeDAO();

    public List<Employee> getAll() throws SQLException {
        return employeeDAO.findAll();
    }

    public Employee getById(int id) throws SQLException {
        return employeeDAO.findById(id);
    }

    public List<Employee> search(String keyword) throws SQLException {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAll();
        }
        return employeeDAO.search(keyword);
    }

    public int addEmployee(Employee employee, String actor) throws InvalidDataException, DuplicateRecordException, SQLException {
        employee.validate();
        if (employeeDAO.existsByEmail(employee.getEmail(), null)) {
            throw new DuplicateRecordException("An employee with email '" + employee.getEmail() + "' already exists.");
        }
        int newId = employeeDAO.insert(employee);
        AuditLogger.log(actor, "EMPLOYEE_ADDED", "ID=" + newId + " Name=" + employee.getName());
        return newId;
    }

    public void updateEmployee(Employee employee, String actor) throws InvalidDataException, DuplicateRecordException, SQLException {
        employee.validate();
        if (employeeDAO.existsByEmail(employee.getEmail(), employee.getEmployeeId())) {
            throw new DuplicateRecordException("Another employee already uses email '" + employee.getEmail() + "'.");
        }
        employeeDAO.update(employee);
        AuditLogger.log(actor, "EMPLOYEE_UPDATED", "ID=" + employee.getEmployeeId());
    }

    public void deleteEmployee(int id, String actor) throws SQLException {
        employeeDAO.delete(id);
        AuditLogger.log(actor, "EMPLOYEE_DELETED", "ID=" + id);
    }

    public int countAll() throws SQLException {
        return employeeDAO.countAll();
    }

    public List<Employee> sortByName(List<Employee> list) {
        list.sort(Comparator.comparing(Employee::getName, String.CASE_INSENSITIVE_ORDER));
        return list;
    }

    public List<Employee> sortBySalaryDesc(List<Employee> list) {
        list.sort(Comparator.comparingDouble(Employee::getSalary).reversed());
        return list;
    }

    public List<Employee> sortByDepartment(List<Employee> list) {
        list.sort(Comparator.comparing(Employee::getDepartmentName, String.CASE_INSENSITIVE_ORDER));
        return list;
    }

    public List<Employee> sortByJoiningDate(List<Employee> list) {
        list.sort(Comparator.comparing(Employee::getJoiningDate));
        return list;
    }

    public List<Employee> sortByExperienceDesc(List<Employee> list) {
        list.sort(Comparator.comparingLong(Employee::getExperienceYears).reversed());
        return list;
    }
}
