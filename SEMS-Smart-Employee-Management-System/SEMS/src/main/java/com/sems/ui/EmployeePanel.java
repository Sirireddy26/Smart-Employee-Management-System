package com.sems.ui;

import com.sems.model.Employee;
import com.sems.model.User;
import com.sems.service.EmployeeService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class EmployeePanel extends JPanel implements Refreshable {

    private final EmployeeService employeeService = new EmployeeService();
    private final User currentUser;

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Name", "Email", "Phone", "Department", "Designation", "Salary", "Joined", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JTextField searchField = UITheme.textField();
    private final JComboBox<Object> sortCombo = UITheme.comboBox();

    public EmployeePanel(User currentUser) {
        this.currentUser = currentUser;
        setLayout(new BorderLayout(0, 16));
        setOpaque(false);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildTable(), BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = UITheme.heading("Employee Directory");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        toolbar.setOpaque(false);

        searchField.setPreferredSize(new Dimension(220, 34));
        searchField.addActionListener(e -> loadData());
        JButton searchBtn = UITheme.ghostButton("Search");
        searchBtn.addActionListener(e -> loadData());

        sortCombo.setModel(new DefaultComboBoxModel<>(new String[]{
                "Sort: ID", "Sort: Name (A-Z)", "Sort: Salary (High-Low)", "Sort: Department",
                "Sort: Joining Date", "Sort: Experience"}));
        sortCombo.setPreferredSize(new Dimension(190, 34));
        sortCombo.addActionListener(e -> loadData());

        JButton addBtn = UITheme.primaryButton("+ Add Employee");
        addBtn.addActionListener(e -> openForm(null));

        JButton editBtn = UITheme.ghostButton("Edit");
        editBtn.addActionListener(e -> editSelected());

        JButton deleteBtn = UITheme.dangerButton("Delete");
        deleteBtn.addActionListener(e -> deleteSelected());

        toolbar.add(searchField);
        toolbar.add(searchBtn);
        toolbar.add(sortCombo);
        toolbar.add(editBtn);
        toolbar.add(deleteBtn);
        toolbar.add(addBtn);

        header.add(title, BorderLayout.WEST);
        header.add(toolbar, BorderLayout.EAST);
        return header;
    }

    private JScrollPane buildTable() {
        UITheme.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(UITheme.SURFACE);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        return scroll;
    }

    @Override
    public void onShow() {
        loadData();
    }

    private void loadData() {
        try {
            List<Employee> employees = employeeService.search(searchField.getText());
            applySort(employees);

            tableModel.setRowCount(0);
            for (Employee e : employees) {
                tableModel.addRow(new Object[]{
                        e.getEmployeeId(), e.getName(), e.getEmail(), e.getPhone(),
                        e.getDepartmentName(), e.getDesignation(),
                        String.format("%,.2f", e.getSalary()), e.getJoiningDate(), e.getStatus()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load employees: " + ex.getMessage());
        }
    }

    private void applySort(List<Employee> employees) {
        switch (sortCombo.getSelectedIndex()) {
            case 1: employeeService.sortByName(employees); break;
            case 2: employeeService.sortBySalaryDesc(employees); break;
            case 3: employeeService.sortByDepartment(employees); break;
            case 4: employeeService.sortByJoiningDate(employees); break;
            case 5: employeeService.sortByExperienceDesc(employees); break;
            default: /* keep natural ID order */ break;
        }
    }

    private void openForm(Employee employee) {
        EmployeeFormDialog dialog = new EmployeeFormDialog(
                (JFrame) SwingUtilities.getWindowAncestor(this), employee, currentUser);
        dialog.setVisible(true);
        if (dialog.wasSaved()) {
            loadData();
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an employee row first.");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        try {
            Employee employee = employeeService.getById(id);
            openForm(employee);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load employee: " + ex.getMessage());
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an employee row first.");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete employee '" + name + "'? This cannot be undone.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                employeeService.deleteEmployee(id, currentUser.getUsername());
                loadData();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Failed to delete employee: " + ex.getMessage());
            }
        }
    }
}
