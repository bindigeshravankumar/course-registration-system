package com.crs.service;

import com.crs.exception.RegistrationException;
import com.crs.model.Course;
import com.crs.model.Student;
import com.crs.repository.Repository;
import com.crs.utility.CsvUtil;
import com.crs.utility.SampleData;
import com.crs.utility.Validator;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;

/**
 * All rules of the system. Collections used:
 *  ArrayList - students and courses in the order they were added
 *  HashMap   - find a student or course by ID; student ID -> registered course IDs
 *  HashSet   - a student's course IDs, with no duplicates
 *  Iterator  - searching, counting, loading and dropping
 */
public class RegistrationService {
    private static final String STUDENTS = "students";
    private static final String COURSES = "courses";
    private static final String ENROLLMENTS = "enrollments";

    private final ArrayList<Student> students = new ArrayList<>();
    private final ArrayList<Course> courses = new ArrayList<>();
    private final HashMap<String, Student> studentsById = new HashMap<>();
    private final HashMap<String, Course> coursesById = new HashMap<>();
    private final HashMap<String, HashSet<String>> enrollments = new HashMap<>();

    private final Repository repository;
    private final StringBuilder warnings = new StringBuilder();
    private boolean loading;   // true while reading files, so nothing is saved back

    public RegistrationService(Repository repository, boolean addSamplesIfNew) throws RegistrationException {
        this.repository = repository;
        boolean isNew = !repository.exists(STUDENTS) && !repository.exists(COURSES)
                && !repository.exists(ENROLLMENTS);
        if (isNew) {
            if (addSamplesIfNew) SampleData.load(this);
            return;
        }
        loading = true;
        load(STUDENTS, 3);
        load(COURSES, 3);
        load(ENROLLMENTS, 2);   // last, because it refers to students and courses
        loading = false;
    }

    // ---------------- Add ----------------

    public Student addStudent(String id, String name, String department) throws RegistrationException {
        String studentId = Validator.studentId(id);
        if (studentsById.containsKey(studentId))
            throw new RegistrationException("A student with ID " + studentId + " already exists.");
        Student student = new Student(studentId,
                Validator.text(name, "Name"), Validator.text(department, "Department"));
        students.add(student);
        studentsById.put(studentId, student);
        enrollments.put(studentId, new HashSet<>());
        saveStudents();
        return student;
    }

    public Course addCourse(String id, String name, String credits) throws RegistrationException {
        String courseId = Validator.courseId(id);
        if (coursesById.containsKey(courseId))
            throw new RegistrationException("A course with ID " + courseId + " already exists.");
        Course course = new Course(courseId,
                Validator.text(name, "Course name"), Validator.credits(credits));
        courses.add(course);
        coursesById.put(courseId, course);
        saveCourses();
        return course;
    }

    // ---------------- Register and drop ----------------

    public void register(String studentId, String courseId) throws RegistrationException {
        Student student = getStudent(studentId);
        Course course = getCourse(courseId);
        HashSet<String> registered = enrollments.get(student.getStudentId());
        // add() returns false when the course is already in the set
        if (!registered.add(course.getCourseId()))
            throw new RegistrationException(student.getName() + " is already registered for "
                    + course.getCourseName() + ".");
        saveEnrollments();
    }

    public void drop(String studentId, String courseId) throws RegistrationException {
        Student student = getStudent(studentId);
        String wanted = Validator.cleanId(courseId);
        Iterator<String> iterator = enrollments.get(student.getStudentId()).iterator();
        while (iterator.hasNext()) {
            if (iterator.next().equals(wanted)) {
                iterator.remove();   // safe removal during a loop
                saveEnrollments();
                return;
            }
        }
        throw new RegistrationException(student.getName() + " is not registered for course '" + wanted + "'.");
    }

    // ---------------- Queries ----------------

    public Student getStudent(String id) throws RegistrationException {
        Student student = studentsById.get(Validator.cleanId(id));
        if (student == null)
            throw new RegistrationException("No student found with ID '" + Validator.cleanId(id) + "'.");
        return student;
    }

    public Course getCourse(String id) throws RegistrationException {
        Course course = coursesById.get(Validator.cleanId(id));
        if (course == null)
            throw new RegistrationException("No course found with ID '" + Validator.cleanId(id) + "'.");
        return course;
    }

    /** Copies, so the screens cannot change the original lists. */
    public List<Student> getStudents() { return new ArrayList<>(students); }

    public List<Course> getCourses() { return new ArrayList<>(courses); }

    public List<Course> getRegisteredCourses(String studentId) throws RegistrationException {
        Student student = getStudent(studentId);
        List<String> ids = new ArrayList<>(enrollments.get(student.getStudentId()));
        Collections.sort(ids);   // a HashSet has no fixed order
        List<Course> result = new ArrayList<>();
        for (String courseId : ids) result.add(coursesById.get(courseId));
        return result;
    }

    public int getTotalCredits(String studentId) throws RegistrationException {
        int total = 0;
        for (Course course : getRegisteredCourses(studentId)) total += course.getCredits();
        return total;
    }

    public int countStudentsIn(String courseId) {
        int count = 0;
        Iterator<HashSet<String>> iterator = enrollments.values().iterator();
        while (iterator.hasNext()) {
            if (iterator.next().contains(courseId)) count++;
        }
        return count;
    }

    public int countRegistrations() {
        int total = 0;
        for (HashSet<String> registered : enrollments.values()) total += registered.size();
        return total;
    }

    /** Matches part of the ID or name, ignoring case. Empty text returns everyone. */
    public List<Student> searchStudents(String text) {
        String keyword = text.trim().toLowerCase();
        List<Student> result = new ArrayList<>();
        Iterator<Student> iterator = students.iterator();
        while (iterator.hasNext()) {
            Student s = iterator.next();
            if (s.getStudentId().toLowerCase().contains(keyword)
                    || s.getName().toLowerCase().contains(keyword)) result.add(s);
        }
        return result;
    }

    public List<Course> searchCourses(String text) {
        String keyword = text.trim().toLowerCase();
        List<Course> result = new ArrayList<>();
        Iterator<Course> iterator = courses.iterator();
        while (iterator.hasNext()) {
            Course c = iterator.next();
            if (c.getCourseId().toLowerCase().contains(keyword)
                    || c.getCourseName().toLowerCase().contains(keyword)) result.add(c);
        }
        return result;
    }

    public String getWarnings() { return warnings.toString().trim(); }

    // ---------------- Files ----------------

    private void load(String table, int columns) throws RegistrationException {
        if (!repository.exists(table)) return;
        try {
            int skipped = 0;
            Iterator<String> iterator = repository.load(table).iterator();
            while (iterator.hasNext()) {
                String line = iterator.next();
                if (line.trim().isEmpty()) continue;
                List<String> v = CsvUtil.split(line);
                try {
                    if (v.size() != columns) throw new RegistrationException("Wrong number of columns.");
                    if (table.equals(STUDENTS)) addStudent(v.get(0), v.get(1), v.get(2));
                    else if (table.equals(COURSES)) addCourse(v.get(0), v.get(1), v.get(2));
                    else register(v.get(0), v.get(1));
                } catch (RegistrationException e) {
                    skipped++;
                }
            }
            if (skipped > 0) {
                repository.backup(table);   // keep the original before any later save
                warnings.append("Skipped ").append(skipped).append(" bad row(s) in ")
                        .append(table).append(".csv (backup saved). ");
            }
        } catch (IOException e) {
            // stop here, so an unreadable file is never overwritten
            throw new RegistrationException("Could not read " + table + ".csv: " + e);
        }
    }

    private void saveStudents() throws RegistrationException {
        List<String> lines = new ArrayList<>();
        for (Student s : students)
            lines.add(CsvUtil.join(s.getStudentId(), s.getName(), s.getDepartment()));
        save(STUDENTS, lines);
    }

    private void saveCourses() throws RegistrationException {
        List<String> lines = new ArrayList<>();
        for (Course c : courses)
            lines.add(CsvUtil.join(c.getCourseId(), c.getCourseName(), String.valueOf(c.getCredits())));
        save(COURSES, lines);
    }

    private void saveEnrollments() throws RegistrationException {
        List<String> lines = new ArrayList<>();
        for (Student s : students) {
            for (String courseId : enrollments.get(s.getStudentId()))
                lines.add(CsvUtil.join(s.getStudentId(), courseId));
        }
        save(ENROLLMENTS, lines);
    }

    private void save(String table, List<String> lines) throws RegistrationException {
        if (loading) return;
        try {
            repository.save(table, lines);
        } catch (IOException e) {
            throw new RegistrationException("The change is shown but could not be saved to file: " + e);
        }
    }
}
