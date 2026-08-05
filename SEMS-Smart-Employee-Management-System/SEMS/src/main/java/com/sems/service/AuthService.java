package com.sems.service;

import com.sems.dao.UserDAO;
import com.sems.exception.AuthenticationException;
import com.sems.model.User;
import com.sems.util.AuditLogger;
import com.sems.util.PasswordUtil;

import java.sql.SQLException;

/** Handles login and password-change flows. Never exposes password hashes outside this class. */
public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    public User login(String username, String plainPassword) throws AuthenticationException, SQLException {
        User user = userDAO.findByUsername(username);
        if (user == null || !PasswordUtil.verifyPassword(plainPassword, user.getPasswordHash())) {
            AuditLogger.log(username, "LOGIN_FAILED", "Invalid username or password");
            throw new AuthenticationException("Invalid username or password.");
        }
        if (!user.isActive()) {
            AuditLogger.log(username, "LOGIN_BLOCKED", "Account is deactivated");
            throw new AuthenticationException("This account has been deactivated. Contact an administrator.");
        }
        AuditLogger.log(username, "LOGIN_SUCCESS", "Role=" + user.getRole());
        return user;
    }

    public void changePassword(User user, String currentPassword, String newPassword)
            throws AuthenticationException, SQLException {
        if (!PasswordUtil.verifyPassword(currentPassword, user.getPasswordHash())) {
            throw new AuthenticationException("Current password is incorrect.");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new AuthenticationException("New password must be at least 6 characters long.");
        }
        String newHash = PasswordUtil.hashPassword(newPassword);
        userDAO.updatePassword(user.getUserId(), newHash);
        user.setPasswordHash(newHash);
        AuditLogger.log(user.getUsername(), "PASSWORD_CHANGED", "-");
    }
}
