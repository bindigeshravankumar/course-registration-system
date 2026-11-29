package com.crs.test;

import com.crs.exception.RegistrationException;
import com.crs.repository.FileRepository;
import com.crs.service.RegistrationService;

import java.nio.file.Files;
import java.nio.file.Path;

/** Plain Java tests, no JUnit needed. */
public class RegistrationServiceTest {
    private static int passed;
    private static int failed;

    private interface Action { void run() throws Exception; }

    private static void check(String name, boolean condition) {
        if (condition) passed++; else failed++;
        System.out.println((condition ? "  [PASS] " : "  [FAIL] ") + name);
    }

    private static void rejects(String name, Action action) throws Exception {
        try {
            action.run();
            check(name, false);
        } catch (RegistrationException e) {
            check(name, true);
        }
    }

    public static void main(String[] args) throws Exception {
        Path folder = Files.createTempDirectory("crs-test");
        RegistrationService s = new RegistrationService(new FileRepository(folder), false);

        System.out.println("1. Add");
        s.addStudent(" s1 ", "Asha, \"A\" Rao", "CSE");
        s.addStudent("S2", "Rohan", "IT");
        s.addCourse("c1", "Java", "3");
        s.addCourse("C2", "Data Structures", "4");
        check("two students stored", s.getStudents().size() == 2);
        check("ID cleaned to capitals", s.getStudent("s1").getStudentId().equals("S1"));
        rejects("duplicate student rejected", () -> s.addStudent("S1", "X", "Y"));
        rejects("duplicate course rejected", () -> s.addCourse("C1", "X", "2"));
        rejects("bad student ID rejected", () -> s.addStudent("101", "X", "Y"));
        rejects("bad course ID rejected", () -> s.addCourse("X1", "X", "2"));
        rejects("empty name rejected", () -> s.addStudent("S3", "  ", "Y"));
        rejects("credits 0 rejected", () -> s.addCourse("C3", "X", "0"));
        rejects("credits text rejected", () -> s.addCourse("C3", "X", "abc"));

        System.out.println("2. Register and drop");
        s.register("S1", "C1");
        s.register("s1", "c2");
        s.register("S2", "C1");
        check("multiple courses", s.getRegisteredCourses("S1").size() == 2);
        check("total credits", s.getTotalCredits("S1") == 7);
        check("students per course", s.countStudentsIn("C1") == 2);
        rejects("duplicate registration rejected", () -> s.register("S1", "C1"));
        rejects("unknown student rejected", () -> s.register("S9", "C1"));
        rejects("unknown course rejected", () -> s.register("S1", "C9"));
        s.drop("S1", "c1");
        check("course dropped", s.getRegisteredCourses("S1").size() == 1);
        rejects("drop of unregistered course rejected", () -> s.drop("S1", "C1"));

        System.out.println("3. Search");
        check("student by part of name", s.searchStudents("asha").size() == 1);
        check("student by ID", s.searchStudents("s2").size() == 1);
        check("course by part of name", s.searchCourses("struct").size() == 1);
        check("no match gives empty list", s.searchCourses("zzz").isEmpty());

        System.out.println("4. Files");
        RegistrationService again = new RegistrationService(new FileRepository(folder), true);
        check("students survive restart", again.getStudents().size() == 2);
        check("commas and quotes survive", again.getStudent("S1").getName().equals("Asha, \"A\" Rao"));
        check("registrations survive restart", again.countRegistrations() == 2);
        check("no warning for good files", again.getWarnings().isEmpty());
        Files.writeString(folder.resolve("students.csv"),
                Files.readString(folder.resolve("students.csv")) + "bad,row\n");
        RegistrationService damaged = new RegistrationService(new FileRepository(folder), false);
        check("good rows still load", damaged.getStudents().size() == 2);
        check("warning shown", damaged.getWarnings().contains("students.csv"));
        try (var files = Files.list(folder)) {
            check("backup created", files.anyMatch(f -> f.toString().endsWith(".bak")));
        }
        RegistrationService fresh = new RegistrationService(
                new FileRepository(folder.resolve("new")), true);
        check("first run adds samples", fresh.getStudents().size() == 4 && fresh.getCourses().size() == 5);

        System.out.println();
        System.out.println("Result: " + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
