# Learning Guide: 10 Steps

Read the steps in order. For the practice programs in Steps 4-7, save the code as `Demo.java` in a **separate folder**, then run `javac Demo.java` and `java Demo`.

## Step 1: Architecture and collections
Screens (`ui`) call the `controller`, which calls `RegistrationService`. The service keeps the collections and saves through `Repository`.

| Collection | Used for |
|---|---|
| `ArrayList` | Students and courses in the order added |
| `HashMap` | Find by ID; student ID to registered course IDs |
| `HashSet` | One student's course IDs without duplicates |
| `Iterator` | Search, count, load and drop |

## Step 2: Student class
Open `model/Student.java`. Fields are `private final`, set once in the constructor and read through getters. This is encapsulation. `toString()` gives the text shown in the student drop-down.

## Step 3: Course class
Open `model/Course.java`. It follows the same pattern. `credits` is an `int` so it can be added up.

## Step 4: ArrayList
An `ArrayList` is a list that grows automatically.

```java
import java.util.ArrayList;

public class Demo {
    public static void main(String[] args) {
        ArrayList<String> students = new ArrayList<>();
        students.add("Asha");
        students.add("Rohan");
        System.out.println(students + " size=" + students.size());
    }
}
```

Output:

```
[Asha, Rohan] size=2
```

## Step 5: HashMap
A `HashMap` finds a value directly by its key. A missing key gives `null`.

```java
import java.util.HashMap;

public class Demo {
    public static void main(String[] args) {
        HashMap<String, String> students = new HashMap<>();
        students.put("S101", "Asha");
        System.out.println(students.get("S101"));
        System.out.println(students.get("S999"));
        System.out.println(students.containsKey("S101"));
    }
}
```

Output:

```
Asha
null
true
```

In the project, the same idea links each student ID to that student's courses:

```java
private final ArrayList<Student> students = new ArrayList<>();
private final ArrayList<Course> courses = new ArrayList<>();
private final HashMap<String, Student> studentsById = new HashMap<>();
private final HashMap<String, Course> coursesById = new HashMap<>();
private final HashMap<String, HashSet<String>> enrollments = new HashMap<>();
```

## Step 6: HashSet
`add()` returns `false` for a value that is already present.

```java
import java.util.HashSet;

public class Demo {
    public static void main(String[] args) {
        HashSet<String> registered = new HashSet<>();
        System.out.println(registered.add("C101"));
        System.out.println(registered.add("C101"));
        System.out.println(registered.size());
    }
}
```

Output:

```
true
false
1
```

## Step 7: Iterator
`hasNext()` checks for another item, `next()` returns it, `remove()` deletes it safely.

```java
import java.util.HashSet;
import java.util.Iterator;

public class Demo {
    public static void main(String[] args) {
        HashSet<String> registered = new HashSet<>();
        registered.add("C101");
        registered.add("C102");

        Iterator<String> iterator = registered.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().equals("C101")) {
                iterator.remove();
            }
        }
        System.out.println(registered);
    }
}
```

Output:

```
[C102]
```

## Step 8: Registering and dropping
```java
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
```

`throw` stops the method and sends a message back. The controller catches it and the screen shows it in red.

## Step 9: Searching and validation
```java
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
```

```java
public static String studentId(String id) throws RegistrationException {
    String clean = cleanId(id);
    if (!clean.matches("S[0-9]+"))
        throw new RegistrationException("Student ID must be S followed by digits, for example S101.");
    return clean;
}

public static int credits(String value) throws RegistrationException {
    String clean = value == null ? "" : value.trim();
    if (!clean.matches("[1-6]"))
        throw new RegistrationException("Credits must be a whole number from 1 to 6.");
    return Integer.parseInt(clean);
}
```

## Step 10: Putting it together
| Order to read | File | Job |
|---|---|---|
| 1 | `main/Main.java` | Creates repository, service, controller and window |
| 2 | `ui/MainFrame.java` | Menu, screens and message bar |
| 3 | `ui/RegisterPanel.java` | One complete screen: button to controller |
| 4 | `controller/RegistrationController.java` | Turns exceptions into messages |
| 5 | `service/RegistrationService.java` | Rules and collections |
| 6 | `repository/FileRepository.java` | Reads and writes CSV files |

Trace one click: **Register Selected Course** -> `RegisterPanel.register()` -> `controller.register()` -> `service.register()` -> `HashSet.add()` -> file saved -> green message.
