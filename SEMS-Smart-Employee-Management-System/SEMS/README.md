# SEMS — Smart Employee Management System

A role-based, full-stack **Core Java desktop application** for managing
employees, departments, attendance, leave, and payroll — built with Swing,
JDBC and clean OOP architecture. Designed to look and feel like a small
internal HR tool a real company might actually run.

![Login screen](docs/screenshots/01_login.png)

---

## Why this project is worth putting on a resume

Most fresher Java portfolios have a CRUD-only console app. SEMS goes further:

- **Layered architecture** — UI → Service → DAO → Database, with each layer
  only knowing about the one below it. Business rules (validation, leave
  balances, payroll formulas, duplicate checks) live in the service layer,
  not scattered across the UI.
- **Real OOP, not just classes** — an abstract `User` class with `AdminUser`
  and `EmployeeUser` subclasses that override `getDashboardTitle()` and
  `getPermissionSummary()` polymorphically; a `Validatable` interface
  implemented by domain objects; custom checked exceptions
  (`InvalidDataException`, `DuplicateRecordException`,
  `AuthenticationException`, `RecordNotFoundException`) instead of generic
  `Exception` everywhere.
- **Security done properly** — passwords are never stored or compared in
  plain text; `PasswordUtil` uses salted SHA-256 with a constant-time
  comparison to resist timing attacks.
- **Zero-setup persistence** — runs against an embedded SQLite database, so
  it works out of the box on any machine with a JDK. A MySQL schema and a
  step-by-step migration guide are included for anyone who wants to run it
  against a real MySQL server instead (see `docs/MYSQL_SETUP.md`).
- **It's genuinely usable** — role-based dashboards, real form validation
  with helpful error messages, CSV report exports, an audit log, and a
  hand-rolled dashboard chart (no external charting library needed).

---

## Features

### Authentication & Roles
- Salted SHA-256 password hashing (never plain text, never reversible)
- Three roles: **Admin**, **HR**, **Employee** — each sees a different
  sidebar and a different set of permissions
- Change-password flow with current-password verification
- Every login, logout, and administrative action is written to
  `data/audit.log`

### Employee Management (Admin / HR)
- Add, edit, delete, search employees
- Sort by name, salary, department, joining date, or experience
- Full field validation (email format, 10-digit phone, required fields,
  duplicate-email detection) with clear inline error messages

### Department Management (Admin / HR)
- Add / edit / delete departments with a manager field
- Live employee-count per department
- Guards against deleting a department that still has employees assigned

### Attendance
- **Staff view:** mark Present / Absent / On Leave / Work From Home for
  every employee on any date, saved in one batch
- **Employee view:** self-mark today's attendance and see full personal
  history

### Leave Management
- **Employee view:** apply for Casual / Sick / Earned leave, see running
  balance against an annual quota (12 / 10 / 15 days respectively), applied
  automatically — the system rejects a request that would exceed what's left
- **Staff view:** approve or reject any pending request

### Payroll
- One-click payslip generation per employee per month
- Automatic calculation: **Allowances (30% of basic)**, **Provident Fund
  (12% of basic)**, and a **progressive income-tax slab** based on the
  annualized salary — all in one auditable formula (see
  `PayrollService.java`)
- **Employee view:** read-only payslip history

### Dashboard (Admin / HR)
- Live KPI cards: total employees, total departments, today's attendance
  percentage, pending leave requests
- A hand-drawn headcount-by-department bar chart (`Graphics2D`, no charting
  library dependency)

### Reports
- One-click CSV export for Employees, Departments, Attendance, Leave, and
  Payroll — ready to open in Excel or attach to an email

---

## Screenshots

| | |
|---|---|
| ![Dashboard](docs/screenshots/02_dashboard.png) | ![Employees](docs/screenshots/03_employees.png) |
| **Admin Dashboard** | **Employee Directory** |
| ![Add Employee](docs/screenshots/04_add_employee.png) | ![Leave Requests](docs/screenshots/05_leave.png) |
| **Add / Edit Employee** | **Leave Requests** |
| ![Reports](docs/screenshots/06_reports.png) | ![My Profile](docs/screenshots/07_employee_profile.png) |
| **Reports (CSV export)** | **Employee Self-Service Profile** |

---

## Getting Started

### Requirements
- **JDK 17 or newer** (tested on JDK 21). Check with `java -version` and
  `javac -version`.
- No database server, no Maven, no internet connection required — the
  SQLite JDBC driver is already bundled in `lib/`.

### Run it

**Linux / macOS**
```bash
./run.sh
```

**Windows**
```bat
run.bat
```

The first run compiles the project automatically (calling `build.sh` /
`build.bat` for you), creates `data/sems.db`, and seeds it with demo
departments, employees, and login accounts. Every run after that starts
instantly.

To rebuild manually at any time:
```bash
./build.sh    # or build.bat on Windows
```

### Demo logins

| Username | Password | Role |
|---|---|---|
| `admin` | `Admin@123` | Administrator (full access) |
| `hr.diya` | `Hr@1234` | HR (full access) |
| `emp.aarav` | `Emp@123` | Employee (self-service only) |

---

## Project Structure

```
SEMS/
├── build.sh / build.bat        Compile the project
├── run.sh / run.bat            Run the project (auto-builds if needed)
├── lib/
│   └── sqlite-jdbc-3.42.0.0.jar    Embedded database driver (bundled, no download needed)
├── src/main/java/com/sems/
│   ├── Main.java                Application entry point
│   ├── model/                   Domain entities (Employee, Department, User hierarchy, enums...)
│   ├── dao/                     JDBC data-access classes (one per table)
│   ├── service/                 Business logic + validation (sits between UI and DAO)
│   ├── exception/                Custom checked exceptions
│   ├── util/                    Password hashing, validation, DB connection, CSV export, audit log
│   └── ui/                      Swing screens (LoginFrame, MainFrame, and one panel per module)
├── src/main/resources/
│   └── schema.sql                SQLite schema, run automatically on first launch
├── docs/
│   ├── mysql_schema.sql          MySQL-flavoured equivalent schema
│   ├── MYSQL_SETUP.md            How to switch from SQLite to a real MySQL server
│   └── screenshots/              README screenshots
└── data/                          Created on first run: sems.db + audit.log
```

---

## Architecture

```
   ┌─────────────┐        ┌──────────────┐        ┌─────────────┐        ┌──────────┐
   │   ui/*      │  --->  │  service/*   │  --->  │   dao/*     │  --->  │  SQLite  │
   │  (Swing)    │ <----  │  (business   │ <----  │  (JDBC)     │ <----  │   / DB   │
   │             │        │   rules)     │        │             │        │          │
   └─────────────┘        └──────────────┘        └─────────────┘        └──────────┘
         ▲                        │
         │                        ▼
         │                model/* (Employee, Department, Attendance,
         │                LeaveRequest, Payroll, User hierarchy...)
         │                        │
         └────────────────────────┘
     util/* (PasswordUtil, ValidationUtil, AuditLogger, CSVExporter, DBConnection)
     cut across every layer
```

- **UI never talks to the database directly.** Every panel calls a service
  method; every service method calls a DAO method. This keeps validation and
  business rules in one place and makes the DAOs trivially swappable (see
  `docs/MYSQL_SETUP.md`).
- **Every list-returning DAO method returns model objects, not
  `ResultSet`s** — the `ResultSet` never leaves the DAO layer.
- **`Refreshable`** is a small interface implemented by any panel that
  should reload its data every time the user navigates to it via the
  sidebar, so switching tabs always shows fresh data without extra
  boilerplate in `MainFrame`.

---

## Key OOP Concepts Demonstrated

| Concept | Where |
|---|---|
| Abstraction | `abstract class User`, `Validatable` interface |
| Inheritance | `AdminUser extends User`, `EmployeeUser extends User` |
| Polymorphism | `getDashboardTitle()` / `getPermissionSummary()` overridden per subtype |
| Encapsulation | All model fields private with getters/setters; validation inside `Employee.validate()` |
| Interfaces | `Validatable`, `Refreshable` |
| Custom Exceptions | `InvalidDataException`, `DuplicateRecordException`, `AuthenticationException`, `RecordNotFoundException` |
| Enums | `Role`, `AttendanceStatus`, `LeaveType`, `LeaveStatus`, `EmployeeStatus` |
| Generics & Collections | `List<Employee>`, `Comparator` chains for sorting, `EnumMap` for leave quotas |

---

## Resume Description (ready to copy)

> **Smart Employee Management System** *(Independent Project)*
> **Java, Swing, JDBC, SQLite, OOP**
> Built a role-based desktop HR management system in Core Java with a
> layered UI → Service → DAO architecture. Implemented salted-hash
> authentication, CRUD operations across five modules (employees,
> departments, attendance, leave, payroll), automatic payroll and leave-
> balance calculations, CSV reporting, and an audit trail — all backed by
> an embedded SQLite database via hand-written JDBC (no ORM).

---

## Notes on the database choice

The project uses **embedded SQLite** instead of MySQL so that anyone —
a recruiter, a professor, a teammate — can clone the repo and run it in
under a minute with nothing installed but a JDK. Every DAO is written
against plain `java.sql` interfaces with no SQLite-specific SQL outside of
`DBConnection.java` and two upsert statements, so migrating to MySQL for a
"real deployment" story is a five-minute change — see
`docs/MYSQL_SETUP.md` for the exact steps and `docs/mysql_schema.sql` for
the equivalent MySQL schema. This is a genuinely good thing to mention in
an interview: it shows you understand the difference between "the database
I happened to use" and "the database abstraction I designed for."

---

## License

Free to use, modify, and submit as coursework or a portfolio project.
