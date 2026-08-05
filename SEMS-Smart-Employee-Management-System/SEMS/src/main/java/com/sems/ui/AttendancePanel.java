package com.sems.ui;

import com.sems.model.*;
import com.sems.service.AttendanceService;
import com.sems.service.EmployeeService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Dual-purpose panel: staff (Admin/HR) mark attendance for every employee on a chosen date;
 * an Employee sees and marks only their own attendance record for today.
 */
public class AttendancePanel extends JPanel implements Refreshable {

    private final AttendanceService attendanceService = new AttendanceService();
    private final EmployeeService employeeService = new EmployeeService();
    private final User currentUser;
    private final boolean isStaff;

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Employee ID", "Name", "Department", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return column == 3;
        }
    };
    private final JTable table = new JTable(tableModel);
    private JTextField dateField;

    public AttendancePanel(User currentUser) {
        this.currentUser = currentUser;
        this.isStaff = currentUser.getRole() != Role.EMPLOYEE;
        setLayout(new BorderLayout(0, 16));
        setOpaque(false);
        add(buildHeader(), BorderLayout.NORTH);

        UITheme.styleTable(table);
        JComboBox<AttendanceStatus> statusEditor = new JComboBox<>(AttendanceStatus.values());
        table.getColumnModel().getColumn(3).setCellEditor(new DefaultCellEditor(statusEditor));
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        String titleText = isStaff ? "Mark Attendance" : "My Attendance History";
        JLabel title = UITheme.heading(titleText);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        toolbar.setOpaque(false);

        if (isStaff) {
            dateField = UITheme.textField();
            dateField.setText(LocalDate.now().toString());
            dateField.setPreferredSize(new Dimension(140, 34));
            JButton loadBtn = UITheme.ghostButton("Load Date");
            loadBtn.addActionListener(e -> loadStaffView());
            JButton saveBtn = UITheme.primaryButton("Save Attendance");
            saveBtn.addActionListener(e -> saveStaffView());
            toolbar.add(new JLabel("  Date (YYYY-MM-DD): "));
            toolbar.add(dateField);
            toolbar.add(loadBtn);
            toolbar.add(saveBtn);
        } else {
            JButton markPresent = UITheme.primaryButton("Mark Present Today");
            markPresent.addActionListener(e -> selfMark(AttendanceStatus.PRESENT));
            JButton markWfh = UITheme.accentButton("Mark Work From Home");
            markWfh.addActionListener(e -> selfMark(AttendanceStatus.WORK_FROM_HOME));
            toolbar.add(markPresent);
            toolbar.add(markWfh);
        }

        header.add(title, BorderLayout.WEST);
        header.add(toolbar, BorderLayout.EAST);
        return header;
    }

    @Override
    public void onShow() {
        if (isStaff) {
            loadStaffView();
        } else {
            loadEmployeeView();
        }
    }

    private void loadStaffView() {
        LocalDate date;
        try {
            date = LocalDate.parse(dateField.getText().trim());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Date must be in YYYY-MM-DD format.");
            return;
        }
        try {
            List<Employee> employees = employeeService.getAll();
            List<Attendance> existing = attendanceService.getForDate(date);

            tableModel.setRowCount(0);
            for (Employee emp : employees) {
                AttendanceStatus status = AttendanceStatus.PRESENT;
                for (Attendance a : existing) {
                    if (a.getEmployeeId() == emp.getEmployeeId()) {
                        status = a.getStatus();
                        break;
                    }
                }
                tableModel.addRow(new Object[]{emp.getEmployeeId(), emp.getName(), emp.getDepartmentName(), status});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load attendance: " + ex.getMessage());
        }
    }

    private void saveStaffView() {
        LocalDate date;
        try {
            date = LocalDate.parse(dateField.getText().trim());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Date must be in YYYY-MM-DD format.");
            return;
        }
        if (table.isEditing()) {
            table.getCellEditor().stopCellEditing();
        }
        try {
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                int empId = (int) tableModel.getValueAt(i, 0);
                AttendanceStatus status = (AttendanceStatus) tableModel.getValueAt(i, 3);
                attendanceService.mark(empId, date, status, currentUser.getUsername());
            }
            JOptionPane.showMessageDialog(this, "Attendance saved for " + date);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to save attendance: " + ex.getMessage());
        }
    }

    private void loadEmployeeView() {
        int empId = ((EmployeeUser) currentUser).getLinkedEmployeeId();
        try {
            List<Attendance> records = attendanceService.getForEmployee(empId);
            tableModel.setColumnIdentifiers(new Object[]{"Date", "Status", "", ""});
            tableModel.setRowCount(0);
            for (Attendance a : records) {
                tableModel.addRow(new Object[]{a.getDate(), a.getStatus(), "", ""});
            }
            table.getColumnModel().getColumn(2).setMinWidth(0);
            table.getColumnModel().getColumn(2).setMaxWidth(0);
            table.getColumnModel().getColumn(3).setMinWidth(0);
            table.getColumnModel().getColumn(3).setMaxWidth(0);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load attendance: " + ex.getMessage());
        }
    }

    private void selfMark(AttendanceStatus status) {
        int empId = ((EmployeeUser) currentUser).getLinkedEmployeeId();
        try {
            attendanceService.mark(empId, LocalDate.now(), status, currentUser.getUsername());
            JOptionPane.showMessageDialog(this, "Marked as " + status + " for today.");
            loadEmployeeView();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to mark attendance: " + ex.getMessage());
        }
    }
}
