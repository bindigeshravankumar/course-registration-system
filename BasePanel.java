package com.crs.ui;

import com.crs.controller.RegistrationController;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/** Parent of every screen (inheritance). Each screen decides how to refresh itself. */
abstract class BasePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    protected final transient RegistrationController controller;
    protected final MainFrame frame;

    BasePanel(MainFrame frame, RegistrationController controller, String title, String subtitle) {
        super(new BorderLayout(0, 14));
        this.frame = frame;
        this.controller = controller;
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 16, 28));
        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);
        header.add(Theme.label(title, Font.BOLD, 24, Theme.TEXT), BorderLayout.NORTH);
        header.add(Theme.label(subtitle, Font.PLAIN, 13, Theme.MUTED), BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);
    }

    /** A left-aligned row of controls. */
    static JPanel row(Component... parts) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        row.setOpaque(false);
        for (Component part : parts) row.add(part);
        return row;
    }

    /** Called every time the screen is opened. */
    abstract void refresh();
}
