package com.crs.controller;

import com.crs.exception.RegistrationException;
import com.crs.model.Course;
import com.crs.model.Student;
import com.crs.service.RegistrationService;

/** Sits between the screens and the service, turning exceptions into messages. */
public class RegistrationController {
    private final RegistrationService service;

    public RegistrationController(RegistrationService service) { this.service = service; }

    public Response addStudent(String id, String name, String department) {
        try {
            Student s = service.addStudent(id, name, department);
            return new Response(true, "Student " + s.getName() + " added.");
        } catch (RegistrationException e) {
            return new Response(false, e.getMessage());
        }
    }

    public Response addCourse(String id, String name, String credits) {
        try {
            Course c = service.addCourse(id, name, credits);
            return new Response(true, "Course " + c.getCourseName() + " added.");
        } catch (RegistrationException e) {
            return new Response(false, e.getMessage());
        }
    }

    public Response register(String studentId, String courseId) {
        try {
            service.register(studentId, courseId);
            return new Response(true, service.getStudent(studentId).getName() + " registered for "
                    + service.getCourse(courseId).getCourseName() + ".");
        } catch (RegistrationException e) {
            return new Response(false, e.getMessage());
        }
    }

    public Response drop(String studentId, String courseId) {
        try {
            service.drop(studentId, courseId);
            return new Response(true, "Course " + courseId + " dropped.");
        } catch (RegistrationException e) {
            return new Response(false, e.getMessage());
        }
    }

    /** For read-only requests the screens use the service directly. */
    public RegistrationService data() { return service; }
}
