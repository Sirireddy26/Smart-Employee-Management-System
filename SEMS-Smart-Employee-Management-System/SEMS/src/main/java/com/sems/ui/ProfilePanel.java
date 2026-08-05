package com.sems.ui;

import com.sems.model.Employee;
import com.sems.model.EmployeeUser;
import com.sems.model.User;
import com.sems.service.EmployeeService;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/** Read-only self-service profile screen shown to Employee-role users. */
public class ProfilePanel extends JPanel implements Refreshable {

    private final EmployeeService employeeService = new EmployeeService();
    private final User currentUser;
    private final JPanel detailsPanel = new JPanel();

    public ProfilePanel(User currentUser) {
        this.currentUser = currentUser;
        setLayout(new BorderLayout(0, 16));
        setOpaque(false);

        JLabel title = UITheme.heading("My Profile");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        add(title, BorderLayout.NORTH);

        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout());
        detailsPanel.setLayout(new GridLayout(0, 2, 12, 14));
        detailsPanel.setOpaque(false);
        card.add(detailsPanel, BorderLayout.NORTH);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(card, BorderLayout.NORTH);
        add(wrapper, BorderLayout.CENTER);
    }

    @Override
    public void onShow() {
        detailsPanel.removeAll();
        if (!(currentUser instanceof EmployeeUser)) {
            return;
        }
        int empId = ((EmployeeUser) currentUser).getLinkedEmployeeId();
        try {
            Employee e = employeeService.getById(empId);
            if (e == null) {
                detailsPanel.add(new JLabel("No linked employee record found."));
            } else {
                addRow("Employee ID", "EMP" + String.format("%04d", e.getEmployeeId()));
                addRow("Full Name", e.getName());
                addRow("Email", e.getEmail());
                addRow("Phone", e.getPhone());
                addRow("Gender", e.getGender());
                addRow("Department", e.getDepartmentName());
                addRow("Designation", e.getDesignation());
                addRow("Joining Date", e.getJoiningDate().toString());
                addRow("Experience", e.getExperienceYears() + " year(s)");
                addRow("Status", e.getStatus().toString());
                addRow("Address", e.getAddress());
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load profile: " + ex.getMessage());
        }
        detailsPanel.revalidate();
        detailsPanel.repaint();
    }

    private void addRow(String label, String value) {
        JLabel l = UITheme.sectionLabel(label.toUpperCase());
        JLabel v = new JLabel(value == null ? "-" : value);
        v.setForeground(UITheme.TEXT_PRIMARY);
        v.setFont(UITheme.FONT_BODY_BOLD);
        detailsPanel.add(l);
        detailsPanel.add(v);
    }
}
