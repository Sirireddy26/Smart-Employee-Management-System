package com.sems.ui;

import com.sems.model.*;
import com.sems.service.EmployeeService;
import com.sems.service.PayrollService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Dual-purpose panel: staff (Admin/HR) generate monthly payslips for any employee;
 * an Employee views their own payslip history read-only.
 */
public class PayrollPanel extends JPanel implements Refreshable {

    private final PayrollService payrollService = new PayrollService();
    private final EmployeeService employeeService = new EmployeeService();
    private final User currentUser;
    private final boolean isStaff;

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Employee", "Period", "Basic", "Allowances", "Bonus", "Tax", "PF", "Net Salary"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private JTextField periodField;

    public PayrollPanel(User currentUser) {
        this.currentUser = currentUser;
        this.isStaff = currentUser.getRole() != Role.EMPLOYEE;
        setLayout(new BorderLayout(0, 16));
        setOpaque(false);
        add(buildHeader(), BorderLayout.NORTH);

        UITheme.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        String titleText = isStaff ? "Payroll" : "My Payslips";
        JLabel title = UITheme.heading(titleText);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        toolbar.setOpaque(false);

        if (isStaff) {
            periodField = UITheme.textField();
            periodField.setText(YearMonth.now().toString());
            periodField.setPreferredSize(new Dimension(110, 34));
            JButton loadBtn = UITheme.ghostButton("Load Period");
            loadBtn.addActionListener(e -> loadStaffView());
            JButton generateBtn = UITheme.primaryButton("+ Generate Payslip");
            generateBtn.addActionListener(e -> openGenerateDialog());
            toolbar.add(new JLabel("  Period (YYYY-MM): "));
            toolbar.add(periodField);
            toolbar.add(loadBtn);
            toolbar.add(generateBtn);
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
        YearMonth period;
        try {
            period = YearMonth.parse(periodField.getText().trim());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Period must be in YYYY-MM format.");
            return;
        }
        try {
            populate(payrollService.getByPeriod(period));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load payroll: " + ex.getMessage());
        }
    }

    private void loadEmployeeView() {
        int empId = ((EmployeeUser) currentUser).getLinkedEmployeeId();
        try {
            populate(payrollService.getByEmployee(empId));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load payslips: " + ex.getMessage());
        }
    }

    private void populate(List<Payroll> payrolls) {
        tableModel.setRowCount(0);
        for (Payroll p : payrolls) {
            tableModel.addRow(new Object[]{p.getEmployeeName(), p.getPayPeriod(),
                    String.format("%,.2f", p.getBasicSalary()), String.format("%,.2f", p.getAllowances()),
                    String.format("%,.2f", p.getBonus()), String.format("%,.2f", p.getTax()),
                    String.format("%,.2f", p.getProvidentFund()), String.format("%,.2f", p.getNetSalary())});
        }
    }

    private void openGenerateDialog() {
        JComboBox<Employee> employeeCombo = new JComboBox<>();
        try {
            List<Employee> employees = employeeService.getAll();
            employeeCombo.setModel(new DefaultComboBoxModel<>(employees.toArray(new Employee[0])));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load employees: " + ex.getMessage());
            return;
        }

        JTextField periodInput = UITheme.textField();
        periodInput.setText(YearMonth.now().toString());
        JTextField bonusField = UITheme.textField();
        bonusField.setText("0");

        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        panel.setBackground(UITheme.SURFACE);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.add(UITheme.sectionLabel("EMPLOYEE"));
        panel.add(employeeCombo);
        panel.add(UITheme.sectionLabel("PAY PERIOD (YYYY-MM)"));
        panel.add(periodInput);
        panel.add(UITheme.sectionLabel("BONUS (OPTIONAL)"));
        panel.add(bonusField);
        JLabel note = new JLabel("<html><i style='color:#93A3B0'>Allowances (30% of basic), tax and PF " +
                "are calculated automatically.</i></html>");
        panel.add(note);

        int result = JOptionPane.showConfirmDialog(this, panel, "Generate Payslip",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                Employee employee = (Employee) employeeCombo.getSelectedItem();
                YearMonth period = YearMonth.parse(periodInput.getText().trim());
                double bonus = Double.parseDouble(bonusField.getText().trim());
                Payroll payslip = payrollService.generatePayslip(employee, period, bonus, currentUser.getUsername());
                JOptionPane.showMessageDialog(this,
                        String.format("Payslip generated for %s (%s)\nNet Salary: %,.2f",
                                employee.getName(), period, payslip.getNetSalary()));
                loadStaffView();
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Period must be in YYYY-MM format.");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Bonus must be a valid number.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
            }
        }
    }
}
