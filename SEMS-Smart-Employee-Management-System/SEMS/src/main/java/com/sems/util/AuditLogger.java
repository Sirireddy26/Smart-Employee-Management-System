package com.sems.util;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Appends a line to data/audit.log for every meaningful administrative
 * action (login, create, update, delete, approve, reject, ...). This gives
 * the project a simple but genuine audit trail, matching real HR systems.
 */
public final class AuditLogger {

    private static final String LOG_FILE = "data" + java.io.File.separator + "audit.log";
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private AuditLogger() {
    }

    public static synchronized void log(String actor, String action, String details) {
        new java.io.File("data").mkdirs();
        String line = String.format("[%s] %-15s %-20s %s",
                LocalDateTime.now().format(FORMAT), actor, action, details);
        try (PrintWriter out = new PrintWriter(new FileWriter(LOG_FILE, true))) {
            out.println(line);
        } catch (IOException e) {
            System.err.println("Failed to write audit log: " + e.getMessage());
        }
    }
}
