package com.sems.ui;

import com.sems.model.EmployeeUser;
import com.sems.model.Role;
import com.sems.model.User;
import com.sems.util.AuditLogger;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/** The main application shell: a left navigation sidebar plus a CardLayout content area. */
public class MainFrame extends JFrame {

    private final User currentUser;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final Map<String, JComponent> cardComponents = new LinkedHashMap<>();
    private String activeCard;

    public MainFrame(User user) {
        super("Smart Employee Management System");
        this.currentUser = user;
        buildUI();
    }

    private void buildUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1024, 700));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.BACKGROUND);
        setLayout(new BorderLayout());

        add(buildSidebar(), BorderLayout.WEST);
        add(buildTopBar(), BorderLayout.NORTH);

        contentPanel.setBackground(UITheme.BACKGROUND);
        contentPanel.setBorder(new EmptyBorder(20, 24, 20, 24));
        registerPanels();
        add(contentPanel, BorderLayout.CENTER);

        String firstCard = currentUser.getRole() == Role.EMPLOYEE ? "profile" : "dashboard";
        showCard(firstCard);
    }

    private JPanel buildTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UITheme.SURFACE);
        topBar.setBorder(new EmptyBorder(14, 24, 14, 24));

        JLabel title = new JLabel(userDashboardTitle());
        title.setFont(UITheme.FONT_HEADING);
        title.setForeground(UITheme.TEXT_PRIMARY);

        JLabel who = new JLabel(currentUser.getUsername() + "  |  " + currentUser.getRole());
        who.setForeground(UITheme.TEXT_SECONDARY);
        who.setFont(UITheme.FONT_BODY);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        JButton changePwd = UITheme.ghostButton("Change Password");
        changePwd.addActionListener(e -> new ChangePasswordDialog(this, currentUser).setVisible(true));
        JButton logout = UITheme.dangerButton("Log Out");
        logout.addActionListener(e -> logout());
        right.add(who);
        right.add(changePwd);
        right.add(logout);

        topBar.add(title, BorderLayout.WEST);
        topBar.add(right, BorderLayout.EAST);
        return topBar;
    }

    private String userDashboardTitle() {
        if (currentUser instanceof EmployeeUser) {
            return "My Workspace";
        }
        return currentUser.getRole() == Role.ADMIN ? "Administrator Control Center" : "HR Operations Dashboard";
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(UITheme.SURFACE);
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(24, 16, 24, 16));

        JLabel brand = new JLabel("SEMS");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 26));
        brand.setForeground(UITheme.CYAN);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.setBorder(new EmptyBorder(0, 8, 28, 0));
        sidebar.add(brand);

        boolean isStaff = currentUser.getRole() != Role.EMPLOYEE;

        if (isStaff) {
            addNavButton(sidebar, "dashboard", "Dashboard");
            addNavButton(sidebar, "employees", "Employees");
            addNavButton(sidebar, "departments", "Departments");
            addNavButton(sidebar, "attendance", "Attendance");
            addNavButton(sidebar, "leave", "Leave Requests");
            addNavButton(sidebar, "payroll", "Payroll");
            addNavButton(sidebar, "reports", "Reports");
        } else {
            addNavButton(sidebar, "profile", "My Profile");
            addNavButton(sidebar, "attendance", "My Attendance");
            addNavButton(sidebar, "leave", "My Leave");
            addNavButton(sidebar, "payroll", "My Payslips");
        }

        sidebar.add(Box.createVerticalGlue());
        JLabel version = new JLabel("SEMS v1.0");
        version.setForeground(UITheme.TEXT_SECONDARY);
        version.setFont(UITheme.FONT_BODY);
        version.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(version);
        return sidebar;
    }

    private void addNavButton(JPanel sidebar, String cardName, String label) {
        JButton button = new JButton(label);
        button.setFont(UITheme.FONT_BODY_BOLD);
        button.setForeground(UITheme.TEXT_PRIMARY);
        button.setBackground(UITheme.SURFACE);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        button.setBorder(new EmptyBorder(10, 12, 10, 12));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> showCard(cardName));
        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(4));
        navButtons.put(cardName, button);
    }

    private void registerPanels() {
        boolean isStaff = currentUser.getRole() != Role.EMPLOYEE;
        if (isStaff) {
            addCard("dashboard", new DashboardPanel());
            addCard("employees", new EmployeePanel(currentUser));
            addCard("departments", new DepartmentPanel(currentUser));
            addCard("attendance", new AttendancePanel(currentUser));
            addCard("leave", new LeavePanel(currentUser));
            addCard("payroll", new PayrollPanel(currentUser));
            addCard("reports", new ReportsPanel());
        } else {
            addCard("profile", new ProfilePanel(currentUser));
            addCard("attendance", new AttendancePanel(currentUser));
            addCard("leave", new LeavePanel(currentUser));
            addCard("payroll", new PayrollPanel(currentUser));
        }
    }

    private void addCard(String name, JComponent panel) {
        contentPanel.add(panel, name);
        cardComponents.put(name, panel);
    }

    private void showCard(String name) {
        cardLayout.show(contentPanel, name);
        activeCard = name;
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(name);
            entry.getValue().setForeground(active ? UITheme.CYAN : UITheme.TEXT_PRIMARY);
            entry.getValue().setContentAreaFilled(active);
            entry.getValue().setBackground(active ? UITheme.SURFACE_LIGHT : UITheme.SURFACE);
        }
        JComponent current = cardComponents.get(name);
        if (current instanceof Refreshable) {
            ((Refreshable) current).onShow();
        }
    }

    private void logout() {
        AuditLogger.log(currentUser.getUsername(), "LOGOUT", "-");
        dispose();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
