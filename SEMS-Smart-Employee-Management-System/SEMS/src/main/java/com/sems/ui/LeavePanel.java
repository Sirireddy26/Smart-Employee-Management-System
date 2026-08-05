package com.sems.ui;

import com.sems.exception.InvalidDataException;
import com.sems.model.*;
import com.sems.service.LeaveService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Dual-purpose panel: staff (Admin/HR) review and approve/reject every leave request;
 * an Employee applies for leave and tracks their own requests and balances.
 */
public class LeavePanel extends JPanel implements Refreshable {

    private final LeaveService leaveService = new LeaveService();
    private final User currentUser;
    private final boolean isStaff;

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Employee", "Type", "From", "To", "Days", "Reason", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JLabel balanceLabel = new JLabel(" ");

    public LeavePanel(User currentUser) {
        this.currentUser = currentUser;
        this.isStaff = currentUser.getRole() != Role.EMPLOYEE;
        setLayout(new BorderLayout(0, 16));
        setOpaque(false);
        add(buildHeader(), BorderLayout.NORTH);

        UITheme.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);
        if (!isStaff) {
            balanceLabel.setForeground(UITheme.TEXT_SECONDARY);
            balanceLabel.setFont(UITheme.FONT_BODY);
            center.add(balanceLabel, BorderLayout.NORTH);
        }
        center.add(scroll, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        String titleText = isStaff ? "Leave Requests" : "My Leave";
        JLabel title = UITheme.heading(titleText);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        toolbar.setOpaque(false);

        if (isStaff) {
            JButton approveBtn = UITheme.primaryButton("Approve Selected");
            approveBtn.addActionListener(e -> decide(true));
            JButton rejectBtn = UITheme.dangerButton("Reject Selected");
            rejectBtn.addActionListener(e -> decide(false));
            toolbar.add(approveBtn);
            toolbar.add(rejectBtn);
        } else {
            JButton applyBtn = UITheme.primaryButton("+ Apply for Leave");
            applyBtn.addActionListener(e -> openApplyDialog());
            toolbar.add(applyBtn);
        }

        header.add(title, BorderLayout.WEST);
        header.add(toolbar, BorderLayout.EAST);
        return header;
    }

    @Override
    public void onShow() {
        loadData();
    }

    private void loadData() {
        try {
            List<LeaveRequest> leaves = isStaff
                    ? leaveService.getAll()
                    : leaveService.getForEmployee(((EmployeeUser) currentUser).getLinkedEmployeeId());

            tableModel.setRowCount(0);
            for (LeaveRequest l : leaves) {
                tableModel.addRow(new Object[]{l.getLeaveId(), l.getEmployeeName(), l.getLeaveType(),
                        l.getFromDate(), l.getToDate(), l.getDurationDays(), l.getReason(), l.getStatus()});
            }

            if (!isStaff) {
                int empId = ((EmployeeUser) currentUser).getLinkedEmployeeId();
                StringBuilder sb = new StringBuilder("Remaining balance this year -> ");
                for (LeaveType type : LeaveType.values()) {
                    int remaining = leaveService.getRemainingBalance(empId, type);
                    int quota = leaveService.getAnnualQuota(type);
                    sb.append(type).append(": ").append(remaining).append("/").append(quota).append("   ");
                }
                balanceLabel.setText(sb.toString());
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load leave requests: " + ex.getMessage());
        }
    }

    private void openApplyDialog() {
        JComboBox<LeaveType> typeCombo = new JComboBox<>(LeaveType.values());
        JTextField fromField = UITheme.textField();
        fromField.setText(LocalDate.now().toString());
        JTextField toField = UITheme.textField();
        toField.setText(LocalDate.now().toString());
        JTextField reasonField = UITheme.textField();

        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        panel.setBackground(UITheme.SURFACE);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.add(UITheme.sectionLabel("LEAVE TYPE"));
        panel.add(typeCombo);
        panel.add(UITheme.sectionLabel("FROM DATE (YYYY-MM-DD)"));
        panel.add(fromField);
        panel.add(UITheme.sectionLabel("TO DATE (YYYY-MM-DD)"));
        panel.add(toField);
        panel.add(UITheme.sectionLabel("REASON"));
        panel.add(reasonField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Apply for Leave",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                LocalDate from = LocalDate.parse(fromField.getText().trim());
                LocalDate to = LocalDate.parse(toField.getText().trim());
                int empId = ((EmployeeUser) currentUser).getLinkedEmployeeId();
                LeaveRequest leave = new LeaveRequest(0, empId, (LeaveType) typeCombo.getSelectedItem(),
                        from, to, reasonField.getText().trim(), LeaveStatus.PENDING);
                leaveService.applyForLeave(leave, currentUser.getUsername());
                loadData();
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Dates must be in YYYY-MM-DD format.");
            } catch (InvalidDataException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Apply", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
            }
        }
    }

    private void decide(boolean approve) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a leave request first.");
            return;
        }
        int leaveId = (int) tableModel.getValueAt(row, 0);
        try {
            leaveService.decide(leaveId, approve, currentUser.getUsername());
            loadData();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to update leave request: " + ex.getMessage());
        }
    }
}
