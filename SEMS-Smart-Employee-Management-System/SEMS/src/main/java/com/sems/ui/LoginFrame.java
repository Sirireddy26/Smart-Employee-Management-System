package com.sems.ui;

import com.sems.exception.AuthenticationException;
import com.sems.model.User;
import com.sems.service.AuthService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.SQLException;

/** The application's entry screen. Authenticates against the users table and hands off to MainFrame. */
public class LoginFrame extends JFrame {

    private final AuthService authService = new AuthService();
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel statusLabel;

    public LoginFrame() {
        super("Smart Employee Management System - Login");
        buildUI();
    }

    private void buildUI() {
        getContentPane().setBackground(UITheme.BACKGROUND);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(920, 560);
        setMinimumSize(new Dimension(760, 480));
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());

        // Left brand panel
        JPanel brandPanel = new JPanel();
        brandPanel.setBackground(UITheme.SURFACE);
        brandPanel.setPreferredSize(new Dimension(400, 560));
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));
        brandPanel.setBorder(new EmptyBorder(50, 40, 50, 40));

        JLabel logo = new JLabel("SEMS");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 42));
        logo.setForeground(UITheme.CYAN);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel tagline = new JLabel("<html>Smart Employee<br>Management System</html>");
        tagline.setFont(UITheme.FONT_TITLE);
        tagline.setForeground(UITheme.TEXT_PRIMARY);
        tagline.setAlignmentX(Component.LEFT_ALIGNMENT);
        tagline.setBorder(new EmptyBorder(14, 0, 20, 0));

        JLabel description = new JLabel("<html><div style='width:280px'>" +
                "A centralized dashboard for employee records, attendance, leave, payroll and performance " +
                "— built on Core Java, JDBC and clean OOP architecture.</div></html>");
        description.setFont(UITheme.FONT_BODY);
        description.setForeground(UITheme.TEXT_SECONDARY);
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        brandPanel.add(logo);
        brandPanel.add(tagline);
        brandPanel.add(description);
        brandPanel.add(Box.createVerticalGlue());

        JLabel demoHint = new JLabel("<html><b style='color:#F5A623'>Demo logins</b><br>" +
                "admin / Admin@123 &nbsp;(Administrator)<br>" +
                "hr.diya / Hr@1234 &nbsp;(HR)<br>" +
                "emp.aarav / Emp@123 &nbsp;(Employee)</html>");
        demoHint.setFont(UITheme.FONT_BODY);
        demoHint.setForeground(UITheme.TEXT_SECONDARY);
        brandPanel.add(demoHint);

        // Right login form panel
        JPanel formPanel = new JPanel();
        formPanel.setBackground(UITheme.BACKGROUND);
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel welcome = UITheme.heading("Welcome back");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JLabel subtitle = new JLabel("Sign in to continue to your dashboard");
        subtitle.setForeground(UITheme.TEXT_SECONDARY);
        subtitle.setFont(UITheme.FONT_BODY);
        subtitle.setBorder(new EmptyBorder(0, 0, 24, 0));

        JLabel userLabel = UITheme.sectionLabel("USERNAME");
        usernameField = UITheme.textField();
        usernameField.setPreferredSize(new Dimension(320, 38));

        JLabel passLabel = UITheme.sectionLabel("PASSWORD");
        passwordField = UITheme.passwordField();
        passwordField.setPreferredSize(new Dimension(320, 38));
        passwordField.addActionListener(this::attemptLogin);

        JButton loginButton = UITheme.primaryButton("Sign In");
        loginButton.setPreferredSize(new Dimension(320, 42));
        loginButton.addActionListener(this::attemptLogin);

        statusLabel = new JLabel(" ");
        statusLabel.setForeground(UITheme.RED);
        statusLabel.setFont(UITheme.FONT_BODY);

        JPanel formBox = new JPanel();
        formBox.setLayout(new BoxLayout(formBox, BoxLayout.Y_AXIS));
        formBox.setBackground(UITheme.BACKGROUND);
        formBox.setBorder(new EmptyBorder(0, 0, 0, 0));
        addLeft(formBox, welcome);
        addLeft(formBox, subtitle);
        addLeft(formBox, userLabel);
        addLeftGap(formBox, usernameField, 4, 14);
        addLeft(formBox, passLabel);
        addLeftGap(formBox, passwordField, 4, 20);
        addLeft(formBox, loginButton);
        addLeftGap(formBox, statusLabel, 12, 0);

        formPanel.add(formBox, gbc);

        GridBagConstraints outer = new GridBagConstraints();
        outer.gridx = 0;
        outer.gridy = 0;
        outer.weighty = 1;
        outer.fill = GridBagConstraints.VERTICAL;
        add(brandPanel, outer);

        outer.gridx = 1;
        outer.weightx = 1;
        outer.fill = GridBagConstraints.BOTH;
        add(formPanel, outer);
    }

    private void addLeft(JPanel container, JComponent comp) {
        comp.setAlignmentX(Component.LEFT_ALIGNMENT);
        container.add(comp);
    }

    private void addLeftGap(JPanel container, JComponent comp, int before, int after) {
        container.add(Box.createVerticalStrut(before));
        comp.setAlignmentX(Component.LEFT_ALIGNMENT);
        comp.setMaximumSize(new Dimension(320, 42));
        container.add(comp);
        container.add(Box.createVerticalStrut(after));
    }

    private void attemptLogin(ActionEvent e) {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter both username and password.");
            return;
        }

        try {
            User user = authService.login(username, password);
            statusLabel.setText(" ");
            dispose();
            SwingUtilities.invokeLater(() -> new MainFrame(user).setVisible(true));
        } catch (AuthenticationException ex) {
            statusLabel.setText(ex.getMessage());
            passwordField.setText("");
        } catch (SQLException ex) {
            statusLabel.setText("Database error: " + ex.getMessage());
        }
    }
}
