# Faculty Workload Management System

A small Java Servlet web application built with Maven for **Apache Tomcat 9**.
It follows the folder structure shown in the reference image and stores records in
a CSV file. It does not require a database.

## Requirements
- JDK 8 or later
- Apache Maven 3.6+
- Apache Tomcat 9.x

## Project structure

```text
FacultyWorkloadManagementSystem/
├── pom.xml
└── src/
    └── main/
        ├── java/
        │   └── com/
        │       └── example/
        │           └── FacultyWorkloadServlet.java
        └── webapp/
            ├── index.html
            └── WEB-INF/
                └── web.xml
```

## Build and run

1. Extract the ZIP file.
2. Open a terminal in the `FacultyWorkloadManagementSystem` folder.
3. Build the WAR:

   ```bash
   mvn clean package
   ```

4. Copy `target/FacultyWorkloadManagementSystem.war` into Tomcat 9's `webapps` folder.
5. Start Tomcat.
6. Open:

   `http://localhost:8080/FacultyWorkloadManagementSystem/`

## CSV storage

The application creates `workloads.csv` automatically in:

- Windows: `%USERPROFILE%/faculty-workload-data/workloads.csv`
- Linux/macOS: `~/faculty-workload-data/workloads.csv`

To choose a different writable folder, start Tomcat with this JVM property:

```text
-Dfaculty.workload.data=/path/to/a/writable/folder
```

The CSV file is created automatically. Each submitted record stores faculty name,
faculty ID, department, subject, weekly teaching hours, and semester.

## Notes
- This is a starter academic project, not a production multi-user system.
- There is no login/authentication or database in this version.
- The servlet uses the `javax.servlet` API, which is compatible with Tomcat 9.
