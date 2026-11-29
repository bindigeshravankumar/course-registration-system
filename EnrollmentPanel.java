package com.crs.ui;

import com.crs.controller.RegistrationController;
import com.crs.exception.RegistrationException;
import com.crs.model.Course;
import com.crs.model.Student;

import java.awt.BorderLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/** View one student's registered courses and drop them. */
class EnrollmentPanel extends BasePanel {
    private static final long serialVersionUID = 1L;
    private final JComboBox<Student> studentBox = new JComboBox<>();
    private final DataTable table = new DataTable("Course ID", "Course Name", "Credits", "Students Enrolled");
    private final JLabel total = Theme.label(" ", Font.BOLD, 13, Theme.TEXT);

    EnrollmentPanel(MainFrame frame, RegistrationController controller) {
        super(frame, controller, "Registered Courses", "View a student's courses, or select one and drop it.");
        studentBox.setFont(Theme.font(Font.PLAIN, 14));
        JPanel middle = new JPanel(new BorderLayout(0, 8));
        middle.setOpaque(false);
        middle.add(row(Theme.label("Student:", Font.BOLD, 13, Theme.TEXT), studentBox), BorderLayout.NORTH);
        middle.add(table);
        add(middle);
        add(row(Theme.button("Drop Selected Course", Theme.ERROR, e -> drop()), total), BorderLayout.SOUTH);
        studentBox.addActionListener(e -> showCourses());
    }

    private void drop() {
        Student student = (Student) studentBox.getSelectedItem();
        String courseId = table.selectedId();
        if (student == null || courseId == null) {
            frame.showMessage("Select a course to drop.", false);
            return;
        }
        int answer = JOptionPane.showConfirmDialog(frame, "Drop " + courseId + " for " + student.getName() + "?",
                "Please confirm", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;
        frame.showMessage(controller.drop(student.getStudentId(), courseId));
        showCourses();
    }

    private void showCourses() {
        Student student = (Student) studentBox.getSelectedItem();
        if (student == null) return;
        try {
            List<Course> courses = controller.data().getRegisteredCourses(student.getStudentId());
            table.showCourses(courses, controller.data());
            total.setText("Total courses: " + courses.size() + "   Total credits: "
                    + controller.data().getTotalCredits(student.getStudentId()));
        } catch (RegistrationException e) {
            frame.showMessage(e.getMessage(), false);
        }
    }

    @Override void refresh() {
        Object selected = studentBox.getSelectedItem();
        studentBox.removeAllItems();
        for (Student s : controller.data().getStudents()) studentBox.addItem(s);
        if (selected != null) studentBox.setSelectedItem(selected);
        showCourses();
    }
}
