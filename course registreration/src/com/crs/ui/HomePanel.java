package com.crs.ui;

import com.crs.controller.RegistrationController;
import com.crs.service.RegistrationService;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Dashboard with totals. */
class HomePanel extends BasePanel {
    private static final long serialVersionUID = 1L;
    private final JLabel students = number();
    private final JLabel courses = number();
    private final JLabel registrations = number();

    HomePanel(MainFrame frame, RegistrationController controller) {
        super(frame, controller, "Dashboard", "Course Registration System Using Java Collection Framework");
        JPanel cards = new JPanel(new GridLayout(1, 3, 18, 0));
        cards.setOpaque(false);
        cards.add(card("Students", students));
        cards.add(card("Available Courses", courses));
        cards.add(card("Registrations", registrations));
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(cards, BorderLayout.NORTH);
        add(top);
    }

    private static JLabel number() {
        JLabel label = Theme.label("0", Font.BOLD, 44, Theme.ACCENT);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        return label;
    }

    private static JPanel card(String title, JLabel value) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(22, 12, 22, 12));
        card.add(value);
        JLabel name = Theme.label(title, Font.PLAIN, 15, Theme.MUTED);
        name.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(name, BorderLayout.SOUTH);
        return card;
    }

    @Override void refresh() {
        RegistrationService data = controller.data();
        students.setText(String.valueOf(data.getStudents().size()));
        courses.setText(String.valueOf(data.getCourses().size()));
        registrations.setText(String.valueOf(data.countRegistrations()));
    }
}
