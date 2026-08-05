package com.sems.service;

import com.sems.dao.DepartmentDAO;
import com.sems.exception.DuplicateRecordException;
import com.sems.exception.InvalidDataException;
import com.sems.model.Department;
import com.sems.util.AuditLogger;
import com.sems.util.ValidationUtil;

import java.sql.SQLException;
import java.util.List;

public class DepartmentService {

    private final DepartmentDAO departmentDAO = new DepartmentDAO();

    public List<Department> getAll() throws SQLException {
        return departmentDAO.findAll();
    }

    public int addDepartment(String name, String manager, String actor)
            throws InvalidDataException, DuplicateRecordException, SQLException {
        if (!ValidationUtil.isNotBlank(name)) {
            throw new InvalidDataException("Department name is required.");
        }
        for (Department d : departmentDAO.findAll()) {
            if (d.getName().equalsIgnoreCase(name.trim())) {
                throw new DuplicateRecordException("Department '" + name + "' already exists.");
            }
        }
        int id = departmentDAO.insert(new Department(0, name.trim(), manager));
        AuditLogger.log(actor, "DEPARTMENT_ADDED", "Name=" + name);
        return id;
    }

    public void updateDepartment(Department department, String actor) throws InvalidDataException, SQLException {
        if (!ValidationUtil.isNotBlank(department.getName())) {
            throw new InvalidDataException("Department name is required.");
        }
        departmentDAO.update(department);
        AuditLogger.log(actor, "DEPARTMENT_UPDATED", "ID=" + department.getDepartmentId());
    }

    public void deleteDepartment(int id, String actor) throws InvalidDataException, SQLException {
        int employeeCount = departmentDAO.countEmployeesInDepartment(id);
        if (employeeCount > 0) {
            throw new InvalidDataException(
                    "Cannot delete this department: " + employeeCount + " employee(s) are still assigned to it.");
        }
        departmentDAO.delete(id);
        AuditLogger.log(actor, "DEPARTMENT_DELETED", "ID=" + id);
    }
}
