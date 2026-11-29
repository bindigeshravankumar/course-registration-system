package com.crs.ui;

import com.crs.model.Course;
import com.crs.model.Student;
import com.crs.service.RegistrationService;

import java.awt.Color;
import java.awt.Font;
import java.util.List;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** A read-only table reused by several screens. */
class DataTable extends JScrollPane {
    private static final long serialVersionUID = 1L;
    private final DefaultTableModel model;
    private final JTable table;

    DataTable(String... columns) {
        model = new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(Theme.font(Font.PLAIN, 13));
        table.getTableHeader().setFont(Theme.font(Font.BOLD, 13));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setViewportView(table);
        getViewport().setBackground(Color.WHITE);
    }

    void showStudents(List<Student> students) {
        model.setRowCount(0);
        for (Student s : students)
            model.addRow(new Object[]{s.getStudentId(), s.getName(), s.getDepartment()});
    }

    void showCourses(List<Course> courses, RegistrationService service) {
        model.setRowCount(0);
        for (Course c : courses)
            model.addRow(new Object[]{c.getCourseId(), c.getCourseName(), c.getCredits(),
                    service.countStudentsIn(c.getCourseId())});
    }

    /** First column (the ID) of the selected row, or null if nothing is selected. */
    String selectedId() {
        int row = table.getSelectedRow();
        return row < 0 ? null : (String) model.getValueAt(row, 0);
    }
}
