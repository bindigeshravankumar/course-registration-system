package com.crs.ui;

import com.crs.controller.RegistrationController;
import com.crs.controller.Response;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Main window: menu on the left, the chosen screen on the right, message bar below. */
public class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JPanel menu = new JPanel(new GridLayout(0, 1, 0, 4));
    private final Map<String, BasePanel> screens = new LinkedHashMap<>();
    private final JLabel messageBar = new JLabel(" ", SwingConstants.CENTER);

    public MainFrame(RegistrationController controller) {
        super("Course Registration System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        menu.setBackground(Theme.SIDEBAR);
        add("Dashboard", new HomePanel(this, controller));
        add("Add Student", new FormPanel(this, controller, "Add Student",
                "All fields are required. Student IDs must be unique.",
                new String[]{"Student ID (example S105)", "Name", "Department"},
                v -> controller.addStudent(v[0], v[1], v[2])));
        add("Add Course", new FormPanel(this, controller, "Add Course",
                "All fields are required. Course IDs must be unique.",
                new String[]{"Course ID (example C106)", "Course Name", "Credits (1-6)"},
                v -> controller.addCourse(v[0], v[1], v[2])));
        add("Students", new ListPanel(this, controller, true));
        add("Courses", new ListPanel(this, controller, false));
        add("Register Course", new RegisterPanel(this, controller));
        add("Registered Courses", new EnrollmentPanel(this, controller));
        menu.add(menuButton("Exit", () -> System.exit(0)));

        JPanel side = new JPanel(new BorderLayout(0, 18));
        side.setBackground(Theme.SIDEBAR);
        side.setBorder(BorderFactory.createEmptyBorder(22, 12, 12, 12));
        side.setPreferredSize(new Dimension(220, 0));
        side.add(Theme.label("Course Portal", Font.BOLD, 21, Color.WHITE), BorderLayout.NORTH);
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(menu, BorderLayout.NORTH);
        side.add(holder);

        messageBar.setOpaque(true);
        messageBar.setForeground(Color.WHITE);
        messageBar.setBackground(Theme.BACKGROUND);
        messageBar.setFont(Theme.font(Font.BOLD, 13));
        messageBar.setPreferredSize(new Dimension(10, 36));

        JPanel right = new JPanel(new BorderLayout());
        right.add(content);
        right.add(messageBar, BorderLayout.SOUTH);
        add(side, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);

        show("Dashboard");
        String warnings = controller.data().getWarnings();
        if (!warnings.isEmpty()) showMessage(warnings, false);
    }

    private void add(String name, BasePanel screen) {
        screens.put(name, screen);
        content.add(screen, name);
        menu.add(menuButton(name, () -> show(name)));
    }

    private JButton menuButton(String text, Runnable action) {
        JButton button = Theme.button(text, Theme.SIDEBAR, e -> action.run());
        button.setHorizontalAlignment(SwingConstants.LEFT);
        return button;
    }

    /** Opens a screen and highlights its menu button. */
    public void show(String name) {
        screens.get(name).refresh();
        cards.show(content, name);
        messageBar.setText(" ");
        messageBar.setBackground(Theme.BACKGROUND);
        for (java.awt.Component part : menu.getComponents()) {
            JButton button = (JButton) part;
            button.setBackground(button.getText().equals(name) ? Theme.ACCENT : Theme.SIDEBAR);
        }
    }

    void showMessage(Response result) { showMessage(result.message, result.ok); }

    void showMessage(String message, boolean ok) {
        messageBar.setText(message);
        messageBar.setBackground(ok ? Theme.OK : Theme.ERROR);
    }
}
