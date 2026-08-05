package com.sems.ui;

import com.sems.exception.DuplicateRecordException;
import com.sems.exception.InvalidDataException;
import com.sems.model.Department;
import com.sems.model.User;
import com.sems.service.DepartmentService;
import com.sems.dao.DepartmentDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class DepartmentPanel extends JPanel implements Refreshable {

    private final DepartmentService departmentService = new DepartmentService();
    private final DepartmentDAO departmentDAO = new DepartmentDAO();
    private final User currentUser;

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Department", "Manager", "Employees"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public DepartmentPanel(User currentUser) {
        this.currentUser = currentUser;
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
        JLabel title = UITheme.heading("Departments");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        toolbar.setOpaque(false);
        JButton addBtn = UITheme.primaryButton("+ Add Department");
        addBtn.addActionListener(e -> openForm(null));
        JButton editBtn = UITheme.ghostButton("Edit");
        editBtn.addActionListener(e -> editSelected());
        JButton deleteBtn = UITheme.dangerButton("Delete");
        deleteBtn.addActionListener(e -> deleteSelected());

        toolbar.add(editBtn);
        toolbar.add(deleteBtn);
        toolbar.add(addBtn);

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
            List<Department> departments = departmentService.getAll();
            tableModel.setRowCount(0);
            for (Department d : departments) {
                int count = departmentDAO.countEmployeesInDepartment(d.getDepartmentId());
                tableModel.addRow(new Object[]{d.getDepartmentId(), d.getName(), d.getManager(), count});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load departments: " + ex.getMessage());
        }
    }

    private void openForm(Department department) {
        JTextField nameField = UITheme.textField();
        JTextField managerField = UITheme.textField();
        if (department != null) {
            nameField.setText(department.getName());
            managerField.setText(department.getManager());
        }

        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        panel.setBackground(UITheme.SURFACE);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.add(UITheme.sectionLabel("DEPARTMENT NAME"));
        panel.add(nameField);
        panel.add(UITheme.sectionLabel("MANAGER"));
        panel.add(managerField);

        int result = JOptionPane.showConfirmDialog(this, panel,
                department == null ? "Add Department" : "Edit Department",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                if (department == null) {
                    departmentService.addDepartment(nameField.getText(), managerField.getText(),
                            currentUser.getUsername());
                } else {
                    department.setName(nameField.getText().trim());
                    department.setManager(managerField.getText().trim());
                    departmentService.updateDepartment(department, currentUser.getUsername());
                }
                loadData();
            } catch (InvalidDataException | DuplicateRecordException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
            }
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a department first.");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        try {
            Department department = null;
            for (Department d : departmentService.getAll()) {
                if (d.getDepartmentId() == id) {
                    department = d;
                    break;
                }
            }
            openForm(department);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load department: " + ex.getMessage());
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a department first.");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete department '" + name + "'?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                departmentService.deleteDepartment(id, currentUser.getUsername());
                loadData();
            } catch (InvalidDataException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Delete", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
            }
        }
    }
}
