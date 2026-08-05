package com.sems.model;

import com.sems.exception.InvalidDataException;
import com.sems.util.ValidationUtil;

import java.time.LocalDate;

/**
 * Core domain entity representing a company employee.
 * Implements {@link Validatable} so callers can validate before every
 * insert/update without duplicating rules across the DAO/service layers.
 */
public class Employee implements Validatable {

    private int employeeId;
    private String name;
    private String email;
    private String phone;
    private String gender;
    private int departmentId;
    private String departmentName; // populated on read for convenience (join)
    private String designation;
    private double salary;
    private LocalDate joiningDate;
    private String address;
    private EmployeeStatus status;

    public Employee(int employeeId, String name, String email, String phone, String gender,
                     int departmentId, String designation, double salary,
                     LocalDate joiningDate, String address, EmployeeStatus status) {
        this.employeeId = employeeId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.gender = gender;
        this.departmentId = departmentId;
        this.designation = designation;
        this.salary = salary;
        this.joiningDate = joiningDate;
        this.address = address;
        this.status = status;
    }

    @Override
    public void validate() throws InvalidDataException {
        if (name == null || name.trim().length() < 2) {
            throw new InvalidDataException("Employee name must be at least 2 characters long.");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new InvalidDataException("Email address is not valid: " + email);
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            throw new InvalidDataException("Phone number must be exactly 10 digits: " + phone);
        }
        if (salary < 0) {
            throw new InvalidDataException("Salary cannot be negative.");
        }
        if (departmentId <= 0) {
            throw new InvalidDataException("A valid department must be selected.");
        }
        if (designation == null || designation.trim().isEmpty()) {
            throw new InvalidDataException("Designation is required.");
        }
        if (joiningDate == null) {
            throw new InvalidDataException("Joining date is required.");
        }
    }

    /** Experience in whole years, derived from the joining date. Used for sorting/reporting. */
    public long getExperienceYears() {
        if (joiningDate == null) {
            return 0;
        }
        return java.time.temporal.ChronoUnit.YEARS.between(joiningDate, LocalDate.now());
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public int getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(int departmentId) {
        this.departmentId = departmentId;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    public LocalDate getJoiningDate() {
        return joiningDate;
    }

    public void setJoiningDate(LocalDate joiningDate) {
        this.joiningDate = joiningDate;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public EmployeeStatus getStatus() {
        return status;
    }

    public void setStatus(EmployeeStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "EMP" + String.format("%04d", employeeId) + " - " + name;
    }
}
