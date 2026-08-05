-- Smart Employee Management System - MySQL schema
-- This is a MySQL-flavoured equivalent of src/main/resources/schema.sql (SQLite).
-- The project ships configured for embedded SQLite so it runs with zero setup;
-- use this file only if you specifically want to run SEMS against a real MySQL server.
-- See docs/MYSQL_SETUP.md for the two code changes required to switch databases.

CREATE DATABASE IF NOT EXISTS sems_db CHARACTER SET utf8mb4;
USE sems_db;

CREATE TABLE departments (
    department_id INT AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(100) NOT NULL UNIQUE,
    manager        VARCHAR(100)
) ENGINE=InnoDB;

CREATE TABLE employees (
    employee_id    INT AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(100) NOT NULL,
    email          VARCHAR(150) NOT NULL UNIQUE,
    phone          VARCHAR(10)  NOT NULL,
    gender         VARCHAR(10),
    department_id  INT NOT NULL,
    designation    VARCHAR(100) NOT NULL,
    salary         DECIMAL(12,2) NOT NULL DEFAULT 0,
    joining_date   DATE NOT NULL,
    address        VARCHAR(255),
    status         ENUM('ACTIVE','ON_LEAVE','RESIGNED','TERMINATED') NOT NULL DEFAULT 'ACTIVE',
    FOREIGN KEY (department_id) REFERENCES departments(department_id)
) ENGINE=InnoDB;

CREATE TABLE users (
    user_id            INT AUTO_INCREMENT PRIMARY KEY,
    username           VARCHAR(50) NOT NULL UNIQUE,
    password_hash      VARCHAR(255) NOT NULL,
    role               ENUM('ADMIN','HR','EMPLOYEE') NOT NULL,
    linked_employee_id INT NULL,
    active             TINYINT(1) NOT NULL DEFAULT 1,
    FOREIGN KEY (linked_employee_id) REFERENCES employees(employee_id)
) ENGINE=InnoDB;

CREATE TABLE attendance (
    attendance_id  INT AUTO_INCREMENT PRIMARY KEY,
    employee_id    INT NOT NULL,
    date           DATE NOT NULL,
    status         ENUM('PRESENT','ABSENT','ON_LEAVE','WORK_FROM_HOME') NOT NULL,
    FOREIGN KEY (employee_id) REFERENCES employees(employee_id),
    UNIQUE KEY uq_employee_date (employee_id, date)
) ENGINE=InnoDB;

CREATE TABLE leave_requests (
    leave_id       INT AUTO_INCREMENT PRIMARY KEY,
    employee_id    INT NOT NULL,
    leave_type     ENUM('CASUAL','SICK','EARNED') NOT NULL,
    from_date      DATE NOT NULL,
    to_date        DATE NOT NULL,
    reason         VARCHAR(255),
    status         ENUM('PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'PENDING',
    FOREIGN KEY (employee_id) REFERENCES employees(employee_id)
) ENGINE=InnoDB;

CREATE TABLE payroll (
    payroll_id     INT AUTO_INCREMENT PRIMARY KEY,
    employee_id    INT NOT NULL,
    pay_period     CHAR(7) NOT NULL,          -- format YYYY-MM
    basic_salary   DECIMAL(12,2) NOT NULL,
    allowances     DECIMAL(12,2) NOT NULL,
    bonus          DECIMAL(12,2) NOT NULL,
    tax            DECIMAL(12,2) NOT NULL,
    provident_fund DECIMAL(12,2) NOT NULL,
    net_salary     DECIMAL(12,2) NOT NULL,
    FOREIGN KEY (employee_id) REFERENCES employees(employee_id),
    UNIQUE KEY uq_employee_period (employee_id, pay_period)
) ENGINE=InnoDB;
