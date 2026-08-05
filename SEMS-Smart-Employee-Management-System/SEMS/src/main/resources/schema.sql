-- Smart Employee Management System - SQLite schema
-- Mirrors the relational design described in docs/DATABASE_DESIGN.md
-- (a MySQL-flavoured version of the same schema lives in docs/mysql_schema.sql)

CREATE TABLE IF NOT EXISTS departments (
    department_id INTEGER PRIMARY KEY AUTOINCREMENT,
    name           TEXT NOT NULL UNIQUE,
    manager        TEXT
);

CREATE TABLE IF NOT EXISTS employees (
    employee_id    INTEGER PRIMARY KEY AUTOINCREMENT,
    name           TEXT NOT NULL,
    email          TEXT NOT NULL UNIQUE,
    phone          TEXT NOT NULL,
    gender         TEXT,
    department_id  INTEGER NOT NULL,
    designation    TEXT NOT NULL,
    salary         REAL NOT NULL DEFAULT 0,
    joining_date   TEXT NOT NULL,
    address        TEXT,
    status         TEXT NOT NULL DEFAULT 'ACTIVE',
    FOREIGN KEY (department_id) REFERENCES departments(department_id)
);

CREATE TABLE IF NOT EXISTS users (
    user_id           INTEGER PRIMARY KEY AUTOINCREMENT,
    username          TEXT NOT NULL UNIQUE,
    password_hash     TEXT NOT NULL,
    role              TEXT NOT NULL,          -- ADMIN, HR, EMPLOYEE
    linked_employee_id INTEGER,
    active            INTEGER NOT NULL DEFAULT 1,
    FOREIGN KEY (linked_employee_id) REFERENCES employees(employee_id)
);

CREATE TABLE IF NOT EXISTS attendance (
    attendance_id  INTEGER PRIMARY KEY AUTOINCREMENT,
    employee_id    INTEGER NOT NULL,
    date           TEXT NOT NULL,
    status         TEXT NOT NULL,
    FOREIGN KEY (employee_id) REFERENCES employees(employee_id),
    UNIQUE (employee_id, date)
);

CREATE TABLE IF NOT EXISTS leave_requests (
    leave_id       INTEGER PRIMARY KEY AUTOINCREMENT,
    employee_id    INTEGER NOT NULL,
    leave_type     TEXT NOT NULL,
    from_date      TEXT NOT NULL,
    to_date        TEXT NOT NULL,
    reason         TEXT,
    status         TEXT NOT NULL DEFAULT 'PENDING',
    FOREIGN KEY (employee_id) REFERENCES employees(employee_id)
);

CREATE TABLE IF NOT EXISTS payroll (
    payroll_id     INTEGER PRIMARY KEY AUTOINCREMENT,
    employee_id    INTEGER NOT NULL,
    pay_period     TEXT NOT NULL,          -- format YYYY-MM
    basic_salary   REAL NOT NULL,
    allowances     REAL NOT NULL,
    bonus          REAL NOT NULL,
    tax            REAL NOT NULL,
    provident_fund REAL NOT NULL,
    net_salary     REAL NOT NULL,
    FOREIGN KEY (employee_id) REFERENCES employees(employee_id),
    UNIQUE (employee_id, pay_period)
);
