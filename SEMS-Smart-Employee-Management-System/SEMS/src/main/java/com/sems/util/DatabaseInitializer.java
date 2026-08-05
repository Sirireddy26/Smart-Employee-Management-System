package com.sems.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

/**
 * Runs schema.sql on first launch and seeds a default administrator plus a
 * handful of demo departments/employees so the application is immediately
 * explorable without any manual data entry.
 */
public final class DatabaseInitializer {

    private DatabaseInitializer() {
    }

    public static void initialize() {
        try {
            Connection conn = DBConnection.getConnection();
            runSchema(conn);
            seedIfEmpty(conn);
        } catch (SQLException | IOException e) {
            throw new IllegalStateException("Failed to initialize the database.", e);
        }
    }

    private static void runSchema(Connection conn) throws SQLException, IOException {
        String sql = readResource("/schema.sql");
        try (Statement st = conn.createStatement()) {
            for (String statement : sql.split(";")) {
                String trimmed = statement.trim();
                if (!trimmed.isEmpty()) {
                    st.execute(trimmed);
                }
            }
        }
    }

    private static String readResource(String path) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (InputStream in = DatabaseInitializer.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IOException("Resource not found on classpath: " + path);
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        return sb.toString();
    }

    private static void seedIfEmpty(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) AS cnt FROM users")) {
            rs.next();
            if (rs.getInt("cnt") > 0) {
                return; // Already seeded on a previous run.
            }
        }

        try (Statement st = conn.createStatement()) {
            // Departments
            st.executeUpdate("INSERT INTO departments (name, manager) VALUES " +
                    "('Human Resources', 'Ananya Rao')," +
                    "('Finance', 'Vikram Shah')," +
                    "('Information Technology', 'Rahul Menon')," +
                    "('Sales', 'Priya Nair')," +
                    "('Marketing', 'Karan Malhotra')," +
                    "('Operations', 'Sneha Iyer')");

            // Demo employees
            st.executeUpdate("INSERT INTO employees " +
                    "(name, email, phone, gender, department_id, designation, salary, joining_date, address, status) VALUES " +
                    "('Aarav Kapoor','aarav.kapoor@semscorp.com','9876543210','Male',3,'Software Engineer',65000,'2023-03-14','Hyderabad, TS','ACTIVE')," +
                    "('Diya Sharma','diya.sharma@semscorp.com','9876543211','Female',1,'HR Executive',48000,'2022-07-01','Bengaluru, KA','ACTIVE')," +
                    "('Rohan Verma','rohan.verma@semscorp.com','9876543212','Male',4,'Sales Associate',42000,'2024-01-19','Pune, MH','ACTIVE')," +
                    "('Ishita Gupta','ishita.gupta@semscorp.com','9876543213','Female',3,'QA Engineer',55000,'2023-11-05','Hyderabad, TS','ACTIVE')," +
                    "('Kabir Singh','kabir.singh@semscorp.com','9876543214','Male',2,'Financial Analyst',60000,'2021-09-23','Mumbai, MH','ACTIVE')");

            // Default login accounts. Password for every seeded account is 'Admin@123' / 'Emp@123'.
            st.executeUpdate("INSERT INTO users (username, password_hash, role, linked_employee_id, active) VALUES " +
                    "('admin', '" + PasswordUtil.hashPassword("Admin@123") + "', 'ADMIN', NULL, 1)," +
                    "('hr.diya', '" + PasswordUtil.hashPassword("Hr@1234") + "', 'HR', 2, 1)," +
                    "('emp.aarav', '" + PasswordUtil.hashPassword("Emp@123") + "', 'EMPLOYEE', 1, 1)");
        }

        AuditLogger.log("SYSTEM", "DB_SEED", "Database initialized with demo departments, employees and accounts.");
    }
}
