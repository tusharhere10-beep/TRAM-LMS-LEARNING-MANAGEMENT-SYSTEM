# Review 1 to Review 2 — Summary of Changes & Evaluation Checklist

---

## 1. Diagnosis of Original Review 1 Project

Analysis of the uploaded Review 1 project identified the following critical gaps:

1. **Missing Core JSP Views (404 Errors):** `index.jsp` (configured as welcome file in `web.xml`), `login.jsp`, `register.jsp`, `courses.jsp`, `courseDetails.jsp`, `myCourses.jsp`, `courseForm.jsp`, and `error.jsp` did not exist.
2. **Missing Frontend Assets:** Both `studentDashboard.jsp` and `adminDashboard.jsp` linked to `css/style.css`, which was missing, and no JavaScript validation or interactivity existed.
3. **Missing Servlets & Broken Links:** `studentDashboard.jsp` and `EnrollmentServlet` referenced `/course-details?id=...`, which had no Servlet. `EnrollmentServlet` redirected to `/my-courses` (GET) despite having no `doGet` method (HTTP 405), and `RegisterServlet` also lacked `doGet`.
4. **Incomplete Admin Module:** `adminDashboard.jsp` displayed only three raw count divs with no navbar, no logout, no course add/edit/delete UI, no students table, and no enrollments view.
5. **Security & Validation Issues:**
   - Passwords were stored and compared in plaintext in `UserDAO`.
   - `RegisterServlet` trusted a client-supplied `role` parameter, allowing anyone to register as `ADMIN`.
   - `DBConnection.java` hardcoded `"password"` directly in Java source code.
   - JSP scriptlets printed user and course fields without HTML escaping (`<%= ... %>`), creating XSS risks.
   - No `AuthFilter` existed to enforce role-based access control across protected routes, and no custom error pages prevented Tomcat from exposing stack traces.
6. **Model & DAO Gaps:** `Enrollment.java` declared `studentEmail` without getter/setter methods; `CourseDAO` lacked search/category filtering; `EnrollmentDAO` lacked `getAllEnrollments()`; and the `course_content` SQL table had no Model or DAO.

---

## 2. Complete List of Review 2 Changes Made

### Backend (Java / Servlets / Filter / DAO / Util)
- **Models (`src/main/java/model/`):**
  - Updated `User.java`, `Student.java`, `Admin.java`, `Course.java` (added `level`, `status`, `createdAt`, `enrolledCount`), and `Enrollment.java` (added missing `studentEmail` getter/setter, `duration`, `courseLevel`, `getStatusLabel()`).
  - Created `CourseContent.java` to map the `course_content` syllabus table.
- **Utilities (`src/main/java/util/`):**
  - Upgraded `DBConnection.java` to load credentials from environment variables or `src/main/resources/db.properties`, use `java.util.logging.Logger`, and expose `testConnection()`.
  - Created `PasswordUtil.java` implementing salted `PBKDF2WithHmacSHA256` hashing and constant-time verification.
  - Created `ValidationUtil.java` providing centralized server-side validation (name, email, phone, password strength, URL scheme allowlist, safe integer parsing) and per-session CSRF token generation/verification.
- **DAO Layer (`src/main/java/dao/`):**
  - Upgraded `UserDAO.java` to hash passwords on registration, verify hashes on login, omit password hashes from session objects, and compute per-student average progress.
  - Upgraded `CourseDAO.java` with parameterized `searchCourses(keyword, category, level)`, `getAllCategories()`, `getCourseCountByCategory()`, `getFeaturedCourses()`, and live enrollment counts.
  - Upgraded `EnrollmentDAO.java` with `getAllEnrollments()`, `getEnrollment()`, completion metrics, duplicate-key (`SQLState 23000`) handling, and 100% `PreparedStatement` usage.
  - Created `CourseContentDAO.java` for reading, adding, and deleting syllabus modules.
- **Security Filter (`src/main/java/filter/`):**
  - Created `AuthFilter.java` enforcing UTF-8 encoding, security headers, `Cache-Control: no-store` on protected routes, CSRF token initialization, and strict `ADMIN` vs `STUDENT` route protection.
- **Servlets (`src/main/java/servlet/`):**
  - Upgraded `LoginServlet.java` (CSRF check, session fixation rotation, MVC redirects), `RegisterServlet.java` (`doGet`, full validation, server-forced `STUDENT` role), `LogoutServlet.java` (POST + GET logout with contextPath), and `EnrollmentServlet.java` (`doGet` for `/my-courses`, safe ID parsing, duplicate prevention, `/update-progress`).
  - Created `HomeServlet.java`, `AdminSetupServlet.java` (self-locking first-run admin setup), `CourseServlet.java` (`/courses`, `/course-details`), `StudentDashboardServlet.java`, `AdminDashboardServlet.java`, and `AdminCourseServlet.java` (complete course + syllabus CRUD).
- **Tests (`src/test/java/util/`):**
  - Added `SecurityAndValidationTest.java` (JUnit 5 suite) and configured `junit-jupiter` + `maven-surefire-plugin` in `pom.xml`.

### Database (`database/lms_database.sql` & `src/main/resources/`)
- Added `IF NOT EXISTS`, expanded `users.password` to `VARCHAR(255)` for salted PBKDF2 hashes, added `level` and `status` columns + `CHECK` constraints + indexes to `courses`, added `CHECK (progress BETWEEN 0 AND 100)` on `enrollments`, added `module_order` to `course_content`, and added idempotent sample course and syllabus seed rows (with zero hardcoded user passwords).
- Added `db.properties` and `db.properties.example`.

### Frontend (JSP / JSTL / CSS3 / Vanilla JS)
- Created responsive, clean CSS3 stylesheet (`src/main/webapp/css/style.css`) and vanilla JS module (`src/main/webapp/js/main.js`) with form validation, live course filtering, tabs, mobile navigation, and inline two-step delete confirmations.
- Created shared XSS-safe fragments (`WEB-INF/views/navbar.jsp`, `WEB-INF/views/footer.jsp`) and all 11 JSP pages (`index.jsp`, `login.jsp`, `register.jsp`, `setupAdmin.jsp`, `courses.jsp`, `courseDetails.jsp`, `studentDashboard.jsp`, `myCourses.jsp`, `adminDashboard.jsp`, `courseForm.jsp`, `error.jsp`).
- Updated `WEB-INF/web.xml` with `HomeServlet` welcome file and custom 403/404/500 error page mappings.

### Documentation & Presentation Deliverables
- Rewrote `README.md` with complete academic documentation, architecture, setup steps, and editable team contribution table.
- Created `documentation/testing_documentation.md` with all 17 structured test cases.
- Created 12-slide Review 2 presentation in both PPTX (`documentation/Online_LMS_Review2_Presentation.pptx`) and PDF (`documentation/Online_LMS_Review2_Presentation.pdf`) formats.

---

## 3. Review 2 Evaluation Rubric Checklist (17 Marks)

### 1. Code Quality & Testing (10 Marks)
- [x] Clean package organization (`model`, `dao`, `servlet`, `filter`, `util`) with strict MVC separation
- [x] Meaningful comments, readable structure, zero DAO scriptlets in JSP views
- [x] 100% JDBC `PreparedStatement` queries with try-with-resources and structured logging
- [x] Input validation on both client (JS) and server (`ValidationUtil`)
- [x] Salted PBKDF2 password hashing, CSRF tokens, session fixation protection, XSS-safe `<c:out>`
- [x] Role-Based Access Control (`AuthFilter`) protecting student-only and admin-only routes
- [x] Graceful custom error pages (`error.jsp`) hiding internal stack traces and SQL details
- [x] Automated JUnit 5 test suite (`SecurityAndValidationTest.java`) + 17-case testing document (`documentation/testing_documentation.md`)
- [ ] *Student action before viva:* Execute `mvn test`, deploy on Tomcat 9 + MySQL, run TC-01 to TC-17, and update `NOT TESTED` to `PASS`

### 2. Teamwork & Collaboration (5 Marks)
- [x] Structured Team Task Division table with editable placeholders in `README.md` and Slide 10
- [x] Clear guide on demonstrating collaboration via GitHub branches, Pull Requests, code reviews, and integration testing
- [ ] *Student action before viva:* Replace placeholder names/roll numbers and push feature-branch commits to your team's GitHub repository

### 3. Innovation / Extra Effort (2 Marks)
- [x] Combined server-side SQL & instant client-side Course Search, Category Tabs, and Difficulty Level Filtering
- [x] Student Progress Tracker (`0%`–`100%`) with visual progress bars and automatic status indicators (`Not Started` / `In Progress` / `Completed`)
- [x] Course Syllabus & Learning Resources Manager (`course_content` table CRUD + unlock on enrollment)
- [x] Admin Analytics Dashboard (KPI cards + proportional Category Distribution bars) and self-locking First-Time Admin Setup
