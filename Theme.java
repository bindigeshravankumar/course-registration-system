package com.crs.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;

/** Shared colours, fonts and ready-made controls. */
final class Theme {
    static final Color SIDEBAR = new Color(0x1E293B);
    static final Color ACCENT = new Color(0x2563EB);
    static final Color BACKGROUND = new Color(0xF1F5F9);
    static final Color TEXT = new Color(0x0F172A);
    static final Color MUTED = new Color(0x64748B);
    static final Color OK = new Color(0x15803D);
    static final Color ERROR = new Color(0xB91C1C);

    private Theme() { }

    static Font font(int style, int size) { return new Font(Font.SANS_SERIF, style, size); }

    static JLabel label(String text, int style, int size, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font(style, size));
        label.setForeground(color);
        return label;
    }

    static JTextField field(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(font(Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xCBD5E1)),
                BorderFactory.createEmptyBorder(7, 8, 7, 8)));
        return field;
    }

    static JButton button(String text, Color color, ActionListener action) {
        JButton button = new JButton(text);
        button.setFont(font(Font.BOLD, 13));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        button.addActionListener(action);
        return button;
    }
}
