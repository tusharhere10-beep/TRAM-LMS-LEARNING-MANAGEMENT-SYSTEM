# TRAM LMS — Online Learning Management System

A full-stack Java Web Application built with **Java 17, Servlets, JSP, JSTL, JDBC, MySQL, HTML5, CSS3, JavaScript, and Maven** for **Apache Tomcat 9**. Upgraded from Review 1 to Review 2 with a complete MVC architecture, secure PBKDF2 password hashing, role-based access control, interactive course search and filtering, syllabus management, and student progress tracking.

---

## 1. Project Overview

**TRAM LMS (Online Learning Management System)** is an academic web platform designed to streamline course delivery and student enrollment for colleges and universities. Students can register, browse and search courses by keyword, category, or difficulty level, inspect structured syllabus modules, enroll without duplicates, and track completion percentages. Administrators manage the entire course catalog, publish syllabus study links, monitor registered students, and review live enrollment records through an analytics-driven console.

---

## 2. Problem Statement

Traditional classroom course management often relies on scattered spreadsheets, static PDFs, and manual registration lists. Students lack a unified portal to discover open courses, inspect syllabus topics before enrolling, and monitor personal learning progress, while faculty administrators face repetitive manual effort tracking enrollments and preventing duplicate registrations.

---

## 3. Objectives

- Deliver a clean, MVC-structured Java Servlet/JSP/JDBC web application suitable for academic deployment on Apache Tomcat 9.
- Enable self-service Student registration, authentication, course browsing, keyword/category/level search, and duplicate-safe enrollment.
- Provide an Administrator console with live statistics, category distribution analytics, full Course CRUD, syllabus module management, student directory, and enrollment monitoring.
- Enforce strong application security: PBKDF2 salted password hashing, CSRF synchronizer tokens, parameterized JDBC `PreparedStatement` queries, XSS-safe JSTL `<c:out>` escaping, and Role-Based Access Control (`AuthFilter`).
- Document systematic testing, modular code organization, teamwork workflows, and practical extra features aligned with the Review 2 evaluation rubric.

---

## 4. Key Features

### Student Module
- Validated student registration (client-side JS + server-side `ValidationUtil`, server-enforced `STUDENT` role).
- Secure sign-in with session fixation protection and safe sign-out with `Cache-Control: no-store`.
- Personal Student Dashboard displaying enrolled count, in-progress count, completed count, average progress, enrolled courses, and recommended open courses.
- Course Catalog with server-side SQL filtering + instant live client-side refinement by keyword, subject category, and difficulty level.
- Detailed Course View with syllabus modules (`course_content`), study resource links, enrollment status, duplicate-enrollment prevention, and interactive progress tracking (`0%` to `100%`).

### Administrator Module
- Self-locking First-Time Administrator Setup (`/setup-admin`) — securely creates the first admin without hardcoded default credentials.
- Admin Console Dashboard with live KPI cards (Students, Courses, Enrollments, Average Completion) and category distribution bars.
- Full Course Management: Create, View, Edit, Status Control (`ACTIVE` / `UPCOMING` / `ARCHIVED`), and Delete (with inline confirmation).
- Syllabus Module Management: Add and remove ordered learning modules and resource URLs per course.
- Registered Students directory (with per-student enrollment count and average progress) and platform-wide Enrollments log.

---

## 5. Technologies Used

| Layer | Technologies |
| :--- | :--- |
| **Backend** | Java 17, Java Servlets 4.0 (`javax.servlet`), JSP 2.3, JSTL 1.2, Servlet Filters |
| **Database & Persistence** | MySQL 8.0+, JDBC (`mysql-connector-j` 8.0.33), DAO Pattern, `PreparedStatement` |
| **Frontend** | HTML5, CSS3 (Responsive Grid/Flexbox), Vanilla ES6 JavaScript |
| **Build & Server** | Apache Maven 3.8+, Apache Tomcat 9.x |
| **Testing** | JUnit 5 (Jupiter 5.10.2), Structured Manual Functional Test Plan |

---

## 6. Project Architecture

The application follows a layered **Model-View-Controller (MVC) + DAO** architecture:

```
Browser (HTML5 / CSS3 / JS)
        │  HTTP Request (GET / POST + CSRF Token)
        ▼
AuthFilter (filter/AuthFilter.java)
  • UTF-8 Encoding, Security Headers, No-Cache on Protected Routes
  • Role-Based Access Control (ADMIN vs STUDENT)
        │
        ▼
Servlet Controllers (servlet/*.java)
  • HomeServlet, LoginServlet, RegisterServlet, AdminSetupServlet, LogoutServlet
  • CourseServlet, EnrollmentServlet, StudentDashboardServlet
  • AdminDashboardServlet, AdminCourseServlet
        │
        ├──▶ ValidationUtil & PasswordUtil (util/*.java)
        ▼
DAO Layer (dao/*.java)  ◀──▶  Models (model/*.java)
  • UserDAO, CourseDAO, EnrollmentDAO, CourseContentDAO
        │  JDBC PreparedStatement via util.DBConnection
        ▼
MySQL Database (lms_database)
  • users, courses, enrollments, course_content
```

---

## 7. Project Structure

```text
TRAM-LMS/
├── pom.xml                                    # Maven WAR build & dependencies
├── README.md                                  # Complete project documentation
├── .gitignore
├── database/
│   └── lms_database.sql                       # Normalized MySQL schema + sample courses
├── documentation/
│   ├── testing_documentation.md               # Review 2 testing plan & 17 test cases
│   ├── changes_and_checklist.md               # Review 1 -> Review 2 changelog & rubric checklist
│   ├── Online_LMS_Review2_Presentation.pptx   # 12-slide Review 2 PowerPoint deck
│   └── Online_LMS_Review2_Presentation.pdf    # 12-page Review 2 PDF deck
└── src/
    ├── main/
    │   ├── java/
    │   │   ├── model/                         # User, Student, Admin, Course, Enrollment, CourseContent
    │   │   ├── dao/                           # UserDAO, CourseDAO, EnrollmentDAO, CourseContentDAO
    │   │   ├── servlet/                       # 10 MVC Servlet controllers
    │   │   ├── filter/                        # AuthFilter (RBAC, headers, cache control)
    │   │   └── util/                          # DBConnection, PasswordUtil, ValidationUtil
    │   ├── resources/
    │   │   ├── db.properties                  # Local JDBC settings
    │   │   └── db.properties.example          # Configuration template
    │   └── webapp/
    │       ├── WEB-INF/
    │       │   ├── web.xml                    # Welcome file, session config, error pages
    │       │   └── views/
    │       │       ├── navbar.jsp             # Shared 3-zone navigation bar
    │       │       └── footer.jsp             # Shared footer & JS bundle
    │       ├── css/style.css                  # Responsive CSS3 design system
    │       ├── js/main.js                     # Client-side validation, filtering & tabs
    │       ├── index.jsp                      # Landing page
    │       ├── login.jsp                      # Sign-in page
    │       ├── register.jsp                   # Student registration page
    │       ├── setupAdmin.jsp                 # One-time administrator setup page
    │       ├── courses.jsp                    # Searchable & filterable course catalog
    │       ├── courseDetails.jsp              # Course overview, syllabus & progress updater
    │       ├── studentDashboard.jsp           # Student dashboard & recommended courses
    │       ├── myCourses.jsp                  # Enrolled courses management table
    │       ├── adminDashboard.jsp             # Admin console with KPIs & management tabs
    │       ├── courseForm.jsp                 # Admin add/edit course & syllabus form
    │       └── error.jsp                      # Graceful 403/404/500 error page
    └── test/
        └── java/
            └── util/
                └── SecurityAndValidationTest.java  # JUnit 5 unit tests
```

---

## 8. Prerequisites

Install the following before running locally:

1. **Java Development Kit (JDK) 17** (`java -version`)
2. **Apache Maven 3.8+** (`mvn -version`)
3. **MySQL Server 8.0+** (or XAMPP / MySQL Workbench)
4. **Apache Tomcat 9.x** *(Important: This project uses `javax.servlet` API 4.0, which requires Tomcat 9.x — not Tomcat 10+, which moved to `jakarta.servlet`.)*

---

## 9. Database Setup (MySQL)

1. Start your local MySQL server.
2. Open MySQL CLI or MySQL Workbench and execute the database script:
   ```bash
   mysql -u root -p < database/lms_database.sql
   ```
3. Verify the 4 tables were created:
   ```sql
   USE lms_database;
   SHOW TABLES;
   -- Expected: course_content, courses, enrollments, users
   ```
4. Configure JDBC credentials in **`src/main/resources/db.properties`**:
   ```properties
   db.url=jdbc:mysql://localhost:3306/lms_database?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   db.username=root
   db.password=YOUR_LOCAL_MYSQL_PASSWORD
   db.driver=com.mysql.cj.jdbc.Driver
   ```
   *(Optional: You can also set environment variables `LMS_DB_URL`, `LMS_DB_USER`, and `LMS_DB_PASSWORD`, which override `db.properties` automatically.)*

---

## 10. Installation & Running with Maven and Apache Tomcat 9

### Option A: Command Line (Maven + Tomcat 9)
```bash
# 1. Run JUnit 5 unit tests and package the WAR file
mvn clean package

# 2. Copy the generated WAR file to Tomcat 9 webapps directory
cp target/online-lms.war /path/to/apache-tomcat-9.x/webapps/

# 3. Start Apache Tomcat 9
/path/to/apache-tomcat-9.x/bin/startup.sh    # Linux/macOS
# or: startup.bat on Windows

# 4. Open in browser
http://localhost:8080/online-lms/
```

### Option B: Eclipse / IntelliJ IDEA
1. Import as **Existing Maven Project** (`pom.xml`).
2. Configure **Apache Tomcat 9** server runtime in the IDE.
3. Update `src/main/resources/db.properties` with your MySQL password.
4. Right-click project -> **Run As -> Run on Server (Tomcat 9)**.

---

## 11. Login, Registration & Admin Account Setup

> **Security Note:** No hardcoded or fake admin passwords are stored in the source code or SQL script.

### Setting Up the Administrator Account (First Run)
1. Start the application on Tomcat 9 and visit:
   `http://localhost:8080/online-lms/setup-admin`
2. Fill in your chosen Administrator Name, Email, Phone, and a strong password (8+ characters with letters and numbers).
3. Submit the form. Your password is salted and hashed via `PBKDF2WithHmacSHA256`, saved in `users` with `role = 'ADMIN'`, and `/setup-admin` automatically locks itself so no additional admins can be created publicly.
4. *(Alternative CLI method)* Generate a PBKDF2 hash after running `mvn compile`:
   ```bash
   java -cp target/classes util.PasswordUtil "YourStrongPassword123"
   ```
   Then insert the returned hash manually into MySQL `users` with `role = 'ADMIN'`.

### Creating & Using a Student Account
1. Visit `http://localhost:8080/online-lms/register` and complete the student registration form.
2. Sign in at `http://localhost:8080/online-lms/login` to access your Student Dashboard, browse/search courses, enroll, and update learning progress.

---

## 12. Extra Features & Innovation (Review 2 Rubric — 2 Marks)

1. **Combined Server-Side & Live Client-Side Search and Filtering**: Filter courses by keyword (title/instructor/category), subject category tabs, and difficulty level (`Beginner` / `Intermediate` / `Advanced`).
2. **Student Progress Tracker & Course Status Indicators**: Enrolled students update progress from `0%` to `100%` with visual progress bars and automatic status transitions (`Not Started` -> `In Progress` -> `Completed`), alongside course availability statuses (`ACTIVE`, `UPCOMING`, `ARCHIVED`).
3. **Structured Course Syllabus & Study Resources Manager**: Activates the `course_content` table so administrators can publish ordered syllabus topics and HTTPS resource links unlocked upon student enrollment.
4. **Analytics-Driven Admin Console & Defense-in-Depth Security**: Live KPI cards, category distribution breakdown bars, PBKDF2 password hashing, per-session CSRF tokens, RBAC `AuthFilter`, and XSS-safe JSTL views.

---

## 13. Testing Summary

- **Automated Unit Tests**: Located in `src/test/java/util/SecurityAndValidationTest.java` (run with `mvn test`). Covers PBKDF2 hashing/verification, input validation, unsafe URL blocking, number parsing, and domain model polymorphism.
- **Functional Test Plan**: Complete 17-case functional test matrix documented in [`documentation/testing_documentation.md`](documentation/testing_documentation.md). End-to-end Tomcat + MySQL test cases are prepared for local execution and verification before Review 2 submission.

---

## 14. Team Contributions (Editable Placeholders)

> *Replace the placeholders below with your actual team members' names, roll numbers, and verified GitHub handles prior to Review 2 submission.*

| Team Member | Roll Number | Primary Responsibilities |
| :--- | :--- | :--- |
| **[Member 1 Name]** | `[Roll No. 1]` | Frontend UI/UX design, responsive CSS3, JSP/JSTL views, client-side JavaScript |
| **[Member 2 Name]** | `[Roll No. 2]` | Servlet controllers, authentication, session management, CSRF & RBAC `AuthFilter` |
| **[Member 3 Name]** | `[Roll No. 3]` | MySQL schema design, JDBC `DBConnection`, DAO classes, PreparedStatement queries |
| **[Member 4 Name]** | `[Roll No. 4]` | JUnit testing, 17-case manual test execution, bug fixing, README & Review 2 slides |

### Demonstrating Collaboration on GitHub
- Use feature branches (`feature/student-module`, `feature/admin-crud`, `feature/ui-redesign`) merged via Pull Requests.
- Write clear, atomic commit messages linked to specific modules.
- Record peer code review comments and attach test verification notes before merging into `main`.

---

## 15. Future Scope

- Quizzes, assignments, and automated score grading per course module.
- Downloadable PDF completion certificates once a student reaches `100%` progress.
- Instructor role separation (allowing faculty to manage only their own courses).
- Email notifications for enrollment confirmation and password recovery.
- Connection pooling (HikariCP) for higher concurrent user loads.

---

## 16. Repository Link

- **GitHub Repository:** `https://github.com/<your-username>/TRAM-ONLINE-MANAGEMENT-SYSTEM-LMS` *(Replace with your actual repository URL)*

---

## License

Developed as a B.Tech Computer Science and Engineering academic project for educational purposes.
