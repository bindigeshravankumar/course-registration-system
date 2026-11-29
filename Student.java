package com.crs.model;

/** One student. Private fields with getters show encapsulation. */
public class Student {
    private final String studentId;
    private final String name;
    private final String department;

    public Student(String studentId, String name, String department) {
        this.studentId = studentId;
        this.name = name;
        this.department = department;
    }

    public String getStudentId() { return studentId; }
    public String getName() { return name; }
    public String getDepartment() { return department; }

    @Override
    public String toString() { return studentId + " - " + name; }
}
