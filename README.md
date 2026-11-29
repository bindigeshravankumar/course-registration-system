# Course Registration System Using Java Collection Framework

Java Swing desktop application to add students and courses, register, view and drop courses, and search. Data is saved in CSV files. Only the JDK is needed.

## Run (Java 17 or later)
Windows: `run.bat`

Linux / macOS: `sh run.sh`

IDE: open this folder, mark `src` as the source folder, run `com.crs.main.Main`. Set the working directory to this folder.

Tests: `sh test.sh` (29 checks). Sample records are added on the first run. To start again, close the program and delete the `data` folder.

## Menu
| Required option | Screen |
|---|---|
| Add Student / Add Course | Add Student / Add Course |
| View Students / Search Student | Students |
| View Available Courses / Search Course | Courses |
| Register Course | Register Course |
| View Registered Courses / Drop Course | Registered Courses |
| Exit | Exit |

## Structure
```
src/com/crs/  main, model, service, repository, controller, ui, utility, exception
test/         plain Java tests
docs/         PBL_Documentation.md, LEARNING_GUIDE.md, test_output.txt, screenshots/
```

## Collections
`ArrayList` (records), `HashMap` (lookup and enrollment), `HashSet` (no duplicate registration), `Iterator` (search, count, load, drop).
