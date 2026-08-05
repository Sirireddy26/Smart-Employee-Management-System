package com.sems.ui;

import com.sems.exception.AuthenticationException;
import com.sems.model.User;
import com.sems.service.AuthService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;

public class ChangePasswordDialog extends JDialog {

    private final AuthService authService = new AuthService();
    private final User user;
    private JPasswordField currentField;
    private JPasswordField newField;
    private JPasswordField confirmField;
    private JLabel statusLabel;

    public ChangePasswordDialog(JFrame owner, User user) {
        super(owner, "Change Password", true);
        this.user = user;
        buildUI();
    }

    private void buildUI() {
        getContentPane().setBackground(UITheme.SURFACE);
        setSize(380, 340);
        setLocationRelativeTo(getOwner());
        setLayout(new BorderLayout());

        JPanel form = new JPanel();
        form.setBackground(UITheme.SURFACE);
        form.setBorder(new EmptyBorder(20, 24, 20, 24));
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        currentField = labeledPasswordField(form, "Current Password");
        newField = labeledPasswordField(form, "New Password");
        confirmField = labeledPasswordField(form, "Confirm New Password");

        statusLabel = new JLabel(" ");
        statusLabel.setForeground(UITheme.RED);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(statusLabel);
        form.add(Box.createVerticalStrut(10));

        JButton save = UITheme.primaryButton("Update Password");
        save.setAlignmentX(Component.LEFT_ALIGNMENT);
        save.addActionListener(e -> submit());
        form.add(save);

        add(form, BorderLayout.CENTER);
    }

    private JPasswordField labeledPasswordField(JPanel form, String label) {
        JLabel l = UITheme.sectionLabel(label.toUpperCase());
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPasswordField field = UITheme.passwordField();
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(400, 36));
        form.add(l);
        form.add(Box.createVerticalStrut(4));
        form.add(field);
        form.add(Box.createVerticalStrut(14));
        return field;
    }

    private void submit() {
        String current = new String(currentField.getPassword());
        String newPass = new String(newField.getPassword());
        String confirm = new String(confirmField.getPassword());

        if (!newPass.equals(confirm)) {
            statusLabel.setText("New passwords do not match.");
            return;
        }
        try {
            authService.changePassword(user, current, newPass);
            JOptionPane.showMessageDialog(this, "Password updated successfully.");
            dispose();
        } catch (AuthenticationException ex) {
            statusLabel.setText(ex.getMessage());
        } catch (SQLException ex) {
            statusLabel.setText("Database error: " + ex.getMessage());
        }
    }
}
