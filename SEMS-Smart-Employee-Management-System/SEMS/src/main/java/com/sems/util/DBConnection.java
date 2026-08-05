package com.sems.util;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Central JDBC connection manager.
 *
 * The system ships configured for embedded SQLite so the whole project runs
 * on any machine with nothing more than a JDK installed -- no database
 * server to set up. The DAO layer only depends on java.sql.Connection, so
 * swapping to MySQL later (see docs/MYSQL_SETUP.md) only means changing the
 * JDBC URL below and pointing the classpath at a MySQL driver jar.
 */
public final class DBConnection {

    private static final String DB_FOLDER = "data";
    private static final String DB_FILE = DB_FOLDER + File.separator + "sems.db";
    private static final String JDBC_URL = "jdbc:sqlite:" + DB_FILE;

    private static Connection sharedConnection;

    private DBConnection() {
    }

    public static synchronized Connection getConnection() throws SQLException {
        if (sharedConnection == null || sharedConnection.isClosed()) {
            new File(DB_FOLDER).mkdirs();
            sharedConnection = DriverManager.getConnection(JDBC_URL);
            try (Statement st = sharedConnection.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON");
            }
        }
        return sharedConnection;
    }

    public static synchronized void closeConnection() {
        if (sharedConnection != null) {
            try {
                sharedConnection.close();
            } catch (SQLException ignored) {
                // Nothing meaningful to do on shutdown failure.
            }
        }
    }
}
