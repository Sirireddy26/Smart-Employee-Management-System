package com.sems.ui;

import com.sems.service.ReportService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;

/** Lets Admin/HR export any module's data as a CSV file, ready to open in Excel or attach to an email. */
public class ReportsPanel extends JPanel {

    private final ReportService reportService = new ReportService();

    public ReportsPanel() {
        setLayout(new BorderLayout(0, 16));
        setOpaque(false);

        JLabel title = UITheme.heading("Reports");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(0, 2, 16, 16));
        grid.setOpaque(false);
        grid.add(reportCard("Employee Report", "Full employee directory with department, designation and salary.",
                () -> reportService.exportEmployeeReport(pickSavePath("employee_report.csv"))));
        grid.add(reportCard("Department Report", "All departments with their assigned manager.",
                () -> reportService.exportDepartmentReport(pickSavePath("department_report.csv"))));
        grid.add(reportCard("Attendance Report (This Month)", "Daily attendance status for every employee this month.",
                () -> reportService.exportAttendanceReport(pickSavePath("attendance_report.csv"),
                        LocalDate.now().getYear(), LocalDate.now().getMonthValue())));
        grid.add(reportCard("Leave Report", "Every leave request ever submitted, with its current status.",
                () -> reportService.exportLeaveReport(pickSavePath("leave_report.csv"))));
        grid.add(reportCard("Payroll Report (This Month)", "Generated payslips for the current pay period.",
                () -> reportService.exportPayrollReport(pickSavePath("payroll_report.csv"), YearMonth.now())));

        add(grid, BorderLayout.CENTER);
    }

    private JPanel reportCard(String name, String description, ReportAction action) {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(0, 10));

        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(UITheme.FONT_BODY_BOLD);
        nameLabel.setForeground(UITheme.TEXT_PRIMARY);

        JLabel descLabel = new JLabel("<html><div style='width:260px'>" + description + "</div></html>");
        descLabel.setForeground(UITheme.TEXT_SECONDARY);
        descLabel.setFont(UITheme.FONT_BODY);

        JButton exportBtn = UITheme.primaryButton("Export CSV");
        exportBtn.addActionListener(e -> {
            try {
                action.run();
            } catch (IllegalStateException cancelled) {
                // user cancelled the file chooser -- do nothing
            } catch (SQLException | IOException ex) {
                JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage());
            }
        });

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(nameLabel, BorderLayout.NORTH);
        top.add(descLabel, BorderLayout.CENTER);

        card.add(top, BorderLayout.CENTER);
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        btnRow.setOpaque(false);
        btnRow.add(exportBtn);
        card.add(btnRow, BorderLayout.SOUTH);
        return card;
    }

    private String pickSavePath(String suggestedName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(suggestedName));
        int result = chooser.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            throw new IllegalStateException("cancelled");
        }
        String path = chooser.getSelectedFile().getAbsolutePath();
        if (!path.toLowerCase().endsWith(".csv")) {
            path += ".csv";
        }
        return path;
    }

    @FunctionalInterface
    private interface ReportAction {
        void run() throws SQLException, IOException;
    }
}
