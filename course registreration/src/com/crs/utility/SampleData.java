package com.crs.utility;

import com.crs.exception.RegistrationException;
import com.crs.service.RegistrationService;

/** Demo records added on the very first run. */
public final class SampleData {
    private SampleData() { }

    public static void load(RegistrationService service) throws RegistrationException {
        service.addStudent("S101", "Asha Rao", "CSE");
        service.addStudent("S102", "Rohan Mehta", "CSE");
        service.addStudent("S103", "Priya Verma", "IT");
        service.addStudent("S104", "Karan Singh", "ECE");

        service.addCourse("C101", "Data Structures", "4");
        service.addCourse("C102", "Java Programming", "3");
        service.addCourse("C103", "Database Systems", "4");
        service.addCourse("C104", "Operating Systems", "3");
        service.addCourse("C105", "Computer Networks", "3");

        service.register("S101", "C101");
        service.register("S101", "C102");
        service.register("S102", "C102");
        service.register("S103", "C103");
    }
}
