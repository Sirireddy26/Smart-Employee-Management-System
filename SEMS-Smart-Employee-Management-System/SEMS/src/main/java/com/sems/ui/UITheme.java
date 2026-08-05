package com.sems.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Central place for the application's dark cyan/amber visual identity.
 * Keeping every color and font in one class means the whole look can be
 * re-skinned by editing a single file.
 */
public final class UITheme {

    public static final Color BACKGROUND = new Color(0x0F, 0x14, 0x1A);
    public static final Color SURFACE = new Color(0x16, 0x1D, 0x26);
    public static final Color SURFACE_LIGHT = new Color(0x1E, 0x27, 0x33);
    public static final Color BORDER = new Color(0x2A, 0x35, 0x42);

    public static final Color CYAN = new Color(0x22, 0xD3, 0xEE);
    public static final Color CYAN_DARK = new Color(0x0E, 0x74, 0x90);
    public static final Color AMBER = new Color(0xF5, 0xA6, 0x23);
    public static final Color GREEN = new Color(0x4A, 0xDE, 0x80);
    public static final Color RED = new Color(0xF8, 0x71, 0x71);

    public static final Color TEXT_PRIMARY = new Color(0xE8, 0xEE, 0xF2);
    public static final Color TEXT_SECONDARY = new Color(0x93, 0xA3, 0xB0);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 13);

    private UITheme() {
    }

    public static void applyGlobalDefaults() {
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("OptionPane.background", SURFACE);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("control", SURFACE);
        UIManager.put("info", SURFACE);
        UIManager.put("nimbusBase", CYAN_DARK);
        UIManager.put("nimbusBlueGrey", SURFACE_LIGHT);
        UIManager.put("text", TEXT_PRIMARY);
    }

    public static JButton primaryButton(String text) {
        JButton button = new JButton(text);
        styleButton(button, CYAN_DARK, CYAN, Color.WHITE);
        return button;
    }

    public static JButton accentButton(String text) {
        JButton button = new JButton(text);
        styleButton(button, new Color(0x8A, 0x5A, 0x10), AMBER, Color.WHITE);
        return button;
    }

    public static JButton dangerButton(String text) {
        JButton button = new JButton(text);
        styleButton(button, new Color(0x7A, 0x22, 0x22), RED, Color.WHITE);
        return button;
    }

    public static JButton ghostButton(String text) {
        JButton button = new JButton(text);
        button.setFont(FONT_BODY_BOLD);
        button.setBackground(SURFACE_LIGHT);
        button.setForeground(TEXT_PRIMARY);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(8, 16, 8, 16));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private static void styleButton(JButton button, Color base, Color hover, Color fg) {
        button.setFont(FONT_BODY_BOLD);
        button.setBackground(base);
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(9, 18, 9, 18));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
        button.setBorderPainted(false);
    }

    public static JTextField textField() {
        JTextField field = new JTextField();
        styleField(field);
        return field;
    }

    public static JPasswordField passwordField() {
        JPasswordField field = new JPasswordField();
        styleField(field);
        return field;
    }

    private static void styleField(JTextField field) {
        field.setBackground(SURFACE_LIGHT);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(CYAN);
        field.setFont(FONT_BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                new EmptyBorder(8, 10, 8, 10)));
    }

    public static JComboBox<Object> comboBox() {
        JComboBox<Object> combo = new JComboBox<>();
        combo.setBackground(SURFACE_LIGHT);
        combo.setForeground(TEXT_PRIMARY);
        combo.setFont(FONT_BODY);
        return combo;
    }

    public static JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_HEADING);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    public static JLabel sectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_BODY_BOLD);
        label.setForeground(TEXT_SECONDARY);
        return label;
    }

    public static void styleTable(JTable table) {
        table.setBackground(SURFACE);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(BORDER);
        table.setSelectionBackground(CYAN_DARK);
        table.setSelectionForeground(Color.WHITE);
        table.setFont(FONT_BODY);
        table.setRowHeight(28);
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(1, 1));
        table.getTableHeader().setBackground(SURFACE_LIGHT);
        table.getTableHeader().setForeground(TEXT_SECONDARY);
        table.getTableHeader().setFont(FONT_BODY_BOLD);
        table.getTableHeader().setReorderingAllowed(false);
    }

    public static JPanel card() {
        JPanel panel = new JPanel();
        panel.setBackground(SURFACE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                new EmptyBorder(16, 18, 16, 18)));
        return panel;
    }
}
