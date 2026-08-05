package com.sems.ui;

import com.sems.exception.DuplicateRecordException;
import com.sems.exception.InvalidDataException;
import com.sems.model.Department;
import com.sems.model.Employee;
import com.sems.model.EmployeeStatus;
import com.sems.model.User;
import com.sems.service.DepartmentService;
import com.sems.service.EmployeeService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Modal add/edit form for a single employee. Field-level validation is delegated to EmployeeService. */
public class EmployeeFormDialog extends JDialog {

    private final EmployeeService employeeService = new EmployeeService();
    private final DepartmentService departmentService = new DepartmentService();
    private final Employee existing;
    private final User currentUser;
    private boolean saved = false;

    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JComboBox<String> genderCombo;
    private JComboBox<Department> departmentCombo;
    private JTextField designationField;
    private JTextField salaryField;
    private JTextField joiningDateField;
    private JTextField addressField;
    private JComboBox<EmployeeStatus> statusCombo;
    private JLabel statusMessage;

    public EmployeeFormDialog(JFrame owner, Employee existing, User currentUser) {
        super(owner, existing == null ? "Add Employee" : "Edit Employee", true);
        this.existing = existing;
        this.currentUser = currentUser;
        buildUI();
    }

    public boolean wasSaved() {
        return saved;
    }

    private void buildUI() {
        getContentPane().setBackground(UITheme.SURFACE);
        setSize(520, 640);
        setLocationRelativeTo(getOwner());
        setLayout(new BorderLayout());

        JPanel form = new JPanel();
        form.setBackground(UITheme.SURFACE);
        form.setBorder(new EmptyBorder(24, 28, 24, 28));
        form.setLayout(new GridLayout(0, 1, 0, 4));

        nameField = addField(form, "Full Name");
        emailField = addField(form, "Email Address");
        phoneField = addField(form, "Phone (10 digits)");

        genderCombo = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        addComboField(form, "Gender", genderCombo);

        departmentCombo = new JComboBox<>();
        loadDepartments();
        addComboField(form, "Department", departmentCombo);

        designationField = addField(form, "Designation");
        salaryField = addField(form, "Monthly Salary");

        joiningDateField = addField(form, "Joining Date (YYYY-MM-DD)");
        addressField = addField(form, "Address");

        statusCombo = new JComboBox<>(EmployeeStatus.values());
        addComboField(form, "Status", statusCombo);

        if (existing != null) {
            populateFields();
        } else {
            joiningDateField.setText(LocalDate.now().toString());
        }

        statusMessage = new JLabel(" ");
        statusMessage.setForeground(UITheme.RED);
        form.add(statusMessage);

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UITheme.SURFACE);
        add(scroll, BorderLayout.CENTER);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonRow.setBackground(UITheme.SURFACE);
        JButton cancel = UITheme.ghostButton("Cancel");
        cancel.addActionListener(e -> dispose());
        JButton save = UITheme.primaryButton(existing == null ? "Add Employee" : "Save Changes");
        save.addActionListener(e -> submit());
        buttonRow.add(cancel);
        buttonRow.add(save);
        add(buttonRow, BorderLayout.SOUTH);
    }

    private void loadDepartments() {
        try {
            List<Department> departments = departmentService.getAll();
            departmentCombo.setModel(new DefaultComboBoxModel<>(departments.toArray(new Department[0])));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load departments: " + ex.getMessage());
        }
    }

    private void populateFields() {
        nameField.setText(existing.getName());
        emailField.setText(existing.getEmail());
        phoneField.setText(existing.getPhone());
        genderCombo.setSelectedItem(existing.getGender());
        for (int i = 0; i < departmentCombo.getItemCount(); i++) {
            if (departmentCombo.getItemAt(i).getDepartmentId() == existing.getDepartmentId()) {
                departmentCombo.setSelectedIndex(i);
                break;
            }
        }
        designationField.setText(existing.getDesignation());
        salaryField.setText(String.valueOf(existing.getSalary()));
        joiningDateField.setText(existing.getJoiningDate().toString());
        addressField.setText(existing.getAddress());
        statusCombo.setSelectedItem(existing.getStatus());
    }

    private JTextField addField(JPanel form, String label) {
        JLabel l = UITheme.sectionLabel(label.toUpperCase());
        JTextField field = UITheme.textField();
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UITheme.SURFACE);
        wrapper.setBorder(new EmptyBorder(6, 0, 6, 0));
        wrapper.add(l, BorderLayout.NORTH);
        wrapper.add(field, BorderLayout.CENTER);
        form.add(wrapper);
        return field;
    }

    private void addComboField(JPanel form, String label, JComboBox<?> combo) {
        JLabel l = UITheme.sectionLabel(label.toUpperCase());
        combo.setBackground(UITheme.SURFACE_LIGHT);
        combo.setForeground(UITheme.TEXT_PRIMARY);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UITheme.SURFACE);
        wrapper.setBorder(new EmptyBorder(6, 0, 6, 0));
        wrapper.add(l, BorderLayout.NORTH);
        wrapper.add(combo, BorderLayout.CENTER);
        form.add(wrapper);
    }

    private void submit() {
        Department dept = (Department) departmentCombo.getSelectedItem();
        if (dept == null) {
            statusMessage.setText("Please add a department first.");
            return;
        }

        double salary;
        LocalDate joiningDate;
        try {
            salary = Double.parseDouble(salaryField.getText().trim());
        } catch (NumberFormatException ex) {
            statusMessage.setText("Salary must be a valid number.");
            return;
        }
        try {
            joiningDate = LocalDate.parse(joiningDateField.getText().trim());
        } catch (DateTimeParseException ex) {
            statusMessage.setText("Joining date must be in YYYY-MM-DD format.");
            return;
        }

        int id = existing == null ? 0 : existing.getEmployeeId();
        Employee employee = new Employee(id, nameField.getText().trim(), emailField.getText().trim(),
                phoneField.getText().trim(), (String) genderCombo.getSelectedItem(), dept.getDepartmentId(),
                designationField.getText().trim(), salary, joiningDate, addressField.getText().trim(),
                (EmployeeStatus) statusCombo.getSelectedItem());

        try {
            if (existing == null) {
                employeeService.addEmployee(employee, currentUser.getUsername());
            } else {
                employeeService.updateEmployee(employee, currentUser.getUsername());
            }
            saved = true;
            dispose();
        } catch (InvalidDataException | DuplicateRecordException ex) {
            statusMessage.setText(ex.getMessage());
        } catch (SQLException ex) {
            statusMessage.setText("Database error: " + ex.getMessage());
        }
    }
}
