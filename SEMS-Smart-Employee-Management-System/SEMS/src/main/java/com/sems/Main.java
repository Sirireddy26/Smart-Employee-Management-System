package com.sems;

import com.sems.ui.LoginFrame;
import com.sems.ui.UITheme;
import com.sems.util.DatabaseInitializer;

import javax.swing.*;

/**
 * Application entry point.
 *
 * Boots the embedded SQLite database (creating and seeding it on first run),
 * applies the dark theme defaults, and shows the login screen.
 */
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception ignored) {
            // Fall back to the platform default look and feel if Nimbus isn't available.
        }
        UITheme.applyGlobalDefaults();

        try {
            DatabaseInitializer.initialize();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Could not initialize the database:\n" + e.getMessage(),
                    "Startup Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
