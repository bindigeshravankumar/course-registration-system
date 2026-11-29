package com.crs.ui;

import com.crs.controller.RegistrationController;
import com.crs.model.Course;
import com.crs.model.Student;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.JComboBox;
import javax.swing.JPanel;

/** Choose a student, select a course and register. */
class RegisterPanel extends BasePanel {
    private static final long serialVersionUID = 1L;
    private final JComboBox<Student> studentBox = new JComboBox<>();
    private final DataTable table = new DataTable("Course ID", "Course Name", "Credits", "Students Enrolled");

    RegisterPanel(MainFrame frame, RegistrationController controller) {
        super(frame, controller, "Register Course",
                "Choose a student, select a course in the table and press Register.");
        studentBox.setFont(Theme.font(Font.PLAIN, 14));
        JPanel middle = new JPanel(new BorderLayout(0, 8));
        middle.setOpaque(false);
        middle.add(row(Theme.label("Student:", Font.BOLD, 13, Theme.TEXT), studentBox), BorderLayout.NORTH);
        middle.add(table);
        add(middle);
        add(row(Theme.button("Register Selected Course", Theme.ACCENT, e -> register())), BorderLayout.SOUTH);
    }

    private void register() {
        Student student = (Student) studentBox.getSelectedItem();
        String courseId = table.selectedId();
        if (student == null || courseId == null) {
            frame.showMessage("Choose a student and select a course first.", false);
            return;
        }
        frame.showMessage(controller.register(student.getStudentId(), courseId));
        showCourses();
    }

    private void showCourses() {
        table.showCourses(controller.data().getCourses(), controller.data());
    }

    @Override void refresh() {
        Object selected = studentBox.getSelectedItem();
        studentBox.removeAllItems();
        for (Student s : controller.data().getStudents()) studentBox.addItem(s);
        if (selected != null) studentBox.setSelectedItem(selected);
        showCourses();
    }
}
