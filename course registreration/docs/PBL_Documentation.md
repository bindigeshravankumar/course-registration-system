# Course Registration System Using Java Collection Framework
*Project Based Learning (PBL) Report*

## 1. Project Objective
To build a Java application that simulates college course registration and shows practical use of `ArrayList`, `HashMap`, `HashSet` and `Iterator`.

## 2. Problem Statement
Manual registration is slow and error-prone: students are entered twice, a course is registered twice and records are hard to find. The system must store students and courses, manage enrollment, reject invalid or duplicate entries, and allow searching.

## 3. Key Features
- Add and view students and available courses
- Register a student for multiple courses; view and drop them
- Search students and courses by part of an ID or name
- Prevent duplicate students, courses and registrations
- Validate input and show clear messages
- Dashboard totals, credits per student and enrollment per course
- Data saved to CSV files (no database)

## 4. Modules
| Package | Classes | Responsibility |
|---|---|---|
| `model` | Student, Course | Data |
| `service` | RegistrationService | Rules and collections |
| `repository` | Repository, FileRepository | File storage |
| `controller` | RegistrationController, Response | Messages for the screens |
| `ui` | MainFrame and screen classes | Swing interface |
| `utility` | Validator, CsvUtil, SampleData | Validation, CSV, demo records |
| `exception` | RegistrationException | Rule errors |
| `main` | Main | Start-up |

## 5. System Architecture
```mermaid
flowchart TD
  UI[Swing screens] --> C[RegistrationController]
  C --> S[RegistrationService]
  UI -- read-only requests --> S
  S --> R[Repository interface]
  R -.implemented by.-> F[FileRepository: CSV files]
```

## 6. Use of the Java Collection Framework
| Collection | Declaration | Why |
|---|---|---|
| `ArrayList` | `students`, `courses`, result lists | Keeps order; easy to display |
| `HashMap` | `studentsById`, `coursesById` | Direct lookup by ID |
| `HashMap` | `enrollments` | Student ID to that student's courses |
| `HashSet` | Value in `enrollments` | A course cannot be stored twice |
| `Iterator` | `searchStudents`, `searchCourses`, `countStudentsIn`, `load`, `drop` | Traversal; `drop` removes safely |

`HashMap` and `HashSet` operations take constant time on average. Searching by part of a name checks every record.

## 7. OOP Concepts
Encapsulation (private fields), inheritance (screens extend `BasePanel`), abstraction (`Repository` interface, abstract `BasePanel`), polymorphism (each screen overrides `refresh()`) and exception handling (`RegistrationException`).

## 8. Algorithm / Working Procedure
1. Start: load the CSV files, or add sample records on the first run.
2. Show the dashboard and wait for the user to choose a screen.
3. Add: validate the ID and fields, reject a duplicate ID, store the object, save.
4. Register: find student and course in the maps, call `add` on the student's set; `false` means duplicate; otherwise save.
5. Drop: confirm, find the course ID with an iterator, remove it, save.
6. Search: compare the keyword with every ID and name and show matches.
7. Show a green success or red error message. Exit closes the program.

## 9. Flowchart: Register Course
```mermaid
flowchart TD
  A([Start]) --> B[Choose student and course]
  B --> C{Both selected?}
  C -- No --> E1[Show error]
  C -- Yes --> D{Student and course exist?}
  D -- No --> E1
  D -- Yes --> F{HashSet add returns true?}
  F -- No --> E2[Show already registered]
  F -- Yes --> G[Save enrollments]
  G --> H{Saved?}
  H -- No --> E3[Show save error]
  H -- Yes --> I[Show success]
  E1 --> Z([End])
  E2 --> Z
  E3 --> Z
  I --> Z
```

## 10. Sample Input and Output
Messages produced by the application's controller, starting from the sample data:

| Input | Colour | Message |
|---|---|---|
| Add Student: S105, Neha Kapoor, CSE | Green | Student Neha Kapoor added. |
| Add Student: S101 (already used) | Red | A student with ID S101 already exists. |
| Add Student: ID 105 | Red | Student ID must be S followed by digits, for example S101. |
| Add Course: C106, Machine Learning, 4 | Green | Course Machine Learning added. |
| Add Course: credits 'nine' | Red | Credits must be a whole number from 1 to 6. |
| Register: S105, C101 | Green | Neha Kapoor registered for Data Structures. |
| Register: S105, C101 again | Red | Neha Kapoor is already registered for Data Structures. |
| Drop: S105, C101 | Green | Course C101 dropped. |

## 11. Screenshots
### Dashboard
![Dashboard](screenshots/01_Dashboard.png)

### Add Student
![Add Student](screenshots/02_AddStudent.png)

### Add Course
![Add Course](screenshots/03_AddCourse.png)

### Students
![Students](screenshots/04_Students.png)

### Courses
![Courses](screenshots/05_Courses.png)

### Register Course
![Register Course](screenshots/06_RegisterCourse.png)

### Registered Courses
![Registered Courses](screenshots/07_RegisteredCourses.png)

## 12. Testing
`RegistrationServiceTest` has 29 checks covering adding, validation, registration, dropping, searching and file storage. Result: **29 passed, 0 failed** (`test_output.txt`).

## 13. Advantages
- Easy-to-use screens
- Duplicate and invalid entries are rejected
- Data remains after closing
- Layers can be changed independently
- No database or external library

## 14. Limitations
- One user on one computer; no login
- No seat limit, prerequisites or timetable check
- Students and courses cannot be edited or deleted
- If a save fails, the change stays on screen but may be lost on exit
- Bad rows in a data file are skipped (a backup copy is kept)

## 15. Future Enhancements
Database storage with JDBC, seat limits and waiting lists, prerequisite and clash checks, edit and delete, login roles, CSV import and export screen, web interface.

## 16. Conclusion
The system carries out the full registration process and gives each required collection a clear job: `ArrayList` for ordered records, `HashMap` for lookup, `HashSet` for uniqueness and `Iterator` for traversal and removal.

## 17. Presentation Explanation
"My project is the Course Registration System Using Java Collection Framework. It is a Java Swing application where students and courses are added, and students register for, view and drop courses. I use ArrayList to keep the records, HashMap to find them by ID and to link students with their courses, HashSet to stop duplicate registration, and Iterator to search and to drop a course. The screens, rules and file storage are in separate packages, and data is saved in CSV files."
