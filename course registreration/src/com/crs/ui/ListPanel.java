package com.crs.ui;

import com.crs.controller.RegistrationController;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** View and search students, or view and search courses. */
class ListPanel extends BasePanel {
    private static final long serialVersionUID = 1L;
    private final boolean forStudents;
    private final JTextField search = Theme.field(24);
    private final JLabel count = Theme.label(" ", Font.BOLD, 13, Theme.MUTED);
    private final DataTable table;

    ListPanel(MainFrame frame, RegistrationController controller, boolean forStudents) {
        super(frame, controller, forStudents ? "Students" : "Available Courses",
                "Type part of an ID or name, then press Search. Leave it empty to see all.");
        this.forStudents = forStudents;
        table = forStudents ? new DataTable("Student ID", "Name", "Department")
                : new DataTable("Course ID", "Course Name", "Credits", "Students Enrolled");
        JPanel middle = new JPanel(new BorderLayout(0, 8));
        middle.setOpaque(false);
        middle.add(row(search, Theme.button("Search", Theme.ACCENT, e -> refresh()),
                Theme.button("Show All", Theme.MUTED, e -> { search.setText(""); refresh(); }), count),
                BorderLayout.NORTH);
        middle.add(table);
        add(middle);
        search.addActionListener(e -> refresh());
    }

    void searchFor(String text) {
        search.setText(text);
        refresh();
    }

    @Override void refresh() {
        int found;
        if (forStudents) {
            var result = controller.data().searchStudents(search.getText());
            table.showStudents(result);
            found = result.size();
        } else {
            var result = controller.data().searchCourses(search.getText());
            table.showCourses(result, controller.data());
            found = result.size();
        }
        count.setText(found == 0 ? "No matching record found." : found + " record(s)");
    }
}
