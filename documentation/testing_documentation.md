# Testing Documentation — TRAM LMS (Online Learning Management System)

**Project:** TRAM LMS — Online Learning Management System  
**Course:** B.Tech Computer Science & Engineering (Review 2)  
**Architecture:** Java 17, Servlets 4.0, JSP/JSTL, JDBC, MySQL 8.0, Apache Tomcat 9  

---

## 1. Testing Strategy & Methodology

To meet the **Review 2 Code Quality & Testing (10 Marks)** rubric, verification is organized into three layers:

1. **Automated Unit Testing (JUnit 5 + Node Validation Tests)**
   - Java JUnit 5 test suite: `src/test/java/util/SecurityAndValidationTest.java` (executed locally with `mvn test`).
   - Client-side validation & catalog filter unit tests: executed against `src/main/webapp/js/main.js`.
2. **Static Code & Schema Consistency Audit**
   - Cross-checked Java package names, Servlet `@WebServlet` routes, JSP forward/redirect paths, JSTL EL property getters, and SQL table/column names against `database/lms_database.sql`.
3. **End-to-End Functional & Security Testing (17 Test Cases)**
   - Covers Student registration, authentication, logout, browsing, search/filter, enrollment, duplicate prevention, Admin CRUD, unauthorized access prevention, and MySQL JDBC connectivity.

> **Honesty & Execution Status Notice:**  
> Because Apache Tomcat 9, JDK 17/Maven, and a live MySQL server were not installed in the automated build environment where these files were generated, **all 17 end-to-end runtime test cases below are honestly marked `NOT TESTED`** pending your local execution on Tomcat 9 + MySQL. After you deploy `target/online-lms.war` locally and verify each case, update the **Actual Result** and **Status (`PASS` / `FAIL`)** columns below before submitting Review 2.

---

## 2. How to Execute Automated Tests Locally

```bash
# Run the Java JUnit 5 test suite (PasswordUtil, ValidationUtil, Domain Models)
mvn test

# Package the complete WAR archive
mvn clean package
```

---

## 3. Functional & Security Test Case Matrix (17 Cases)

| Test ID | Test Description | Test Input | Expected Result | Actual Result | Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TC-01** | Student registration with valid data | Name: `Aarav Patel`, Email: `aarav@college.edu`, Phone: `9876543210`, Password/Confirm: `Campus2026` | Account saved in `users` with `role='STUDENT'` and PBKDF2 password hash; redirects to `/login` with success message. | Pending local Tomcat 9 + MySQL run | **NOT TESTED** |
| **TC-02** | Student registration with invalid data | Empty name, invalid email `abc@`, short password `123`, mismatched confirm password | Client-side validation highlights invalid fields; server-side `RegisterServlet` rejects submission and displays error without DB insert. | Pending local Tomcat 9 + MySQL run | **NOT TESTED** |
| **TC-03** | Student login with valid credentials | Registered student email `aarav@college.edu` and password `Campus2026` | Password verified via PBKDF2; session ID rotated; redirects to `/student/dashboard` displaying student's name and stats. | Pending local Tomcat 9 + MySQL run | **NOT TESTED** |
| **TC-04** | Login with invalid credentials | Email: `aarav@college.edu`, Password: `WrongPassword9` | Authentication fails; user stays on `/login` with generic error `"Invalid email or password..."`; no stack trace shown. | Pending local Tomcat 9 + MySQL run | **NOT TESTED** |
| **TC-05** | Secure logout & back-button cache check | Authenticated user clicks `Sign Out` button (`POST /logout` with CSRF token), then presses browser Back button | Session invalidated; `Cache-Control: no-store` prevents viewing cached dashboard; redirects to `/login?message=...`. | Pending local Tomcat 9 + MySQL run | **NOT TESTED** |
| **TC-06** | Course browsing | Navigate to `/courses` as guest or signed-in student | Displays all non-archived courses from MySQL with category, level, duration, instructor, enrollment count, and Details link. | Pending local Tomcat 9 + MySQL run | **NOT TESTED** |
| **TC-07** | Course search & category/level filtering | Search keyword `Java`, Category: `Web Development`, Level: `Intermediate` on `/courses` | `CourseDAO.searchCourses` executes parameterized `LIKE` query; displays matching courses; Reset restores full list. | Pending local Tomcat 9 + MySQL run | **NOT TESTED** |
| **TC-08** | Course enrollment | Signed-in student opens `/course-details?id=1` and submits `Enroll in This Course` | Row inserted into `enrollments` (`progress=0`); redirects back with confirmation; course shows `Enrolled` status and syllabus links. | Pending local Tomcat 9 + MySQL run | **NOT TESTED** |
| **TC-09** | Duplicate enrollment prevention | Already-enrolled student submits `POST /enroll` again for `courseId=1` | Application check (`isAlreadyEnrolled`) and DB `UNIQUE(student_id, course_id)` block duplicate row; displays `"You are already enrolled"` info message. | Pending local Tomcat 9 + MySQL run | **NOT TESTED** |
| **TC-10** | Student dashboard & progress update | Signed-in student visits `/student/dashboard`, opens course, updates progress to `50%` | Dashboard displays accurate enrolled count, average progress, enrolled cards, recommended courses; updating progress persists `50%` and status `In Progress`. | Pending local Tomcat 9 + MySQL run | **NOT TESTED** |
| **TC-11** | Admin setup & Admin login | Create admin via `/setup-admin`, then sign in via `/login` with admin credentials | `/setup-admin` creates `ADMIN` account and locks itself; admin login redirects to `/admin/dashboard`. | Pending local Tomcat 9 + MySQL run | **NOT TESTED** |
| **TC-12** | Admin add course | Admin visits `/admin/course/add`, submits valid title, instructor, category, duration, level, status, and description (>= 20 chars) | Course inserted into `courses` table; redirects to `/admin/dashboard` with success message; course appears in catalog and table. | Pending local Tomcat 9 + MySQL run | **NOT TESTED** |
| **TC-13** | Admin update course & add syllabus module | Admin clicks `Edit` on an existing course, updates duration/status, and adds a syllabus module with `https://` link | Changes saved via `CourseDAO.updateCourse` and `CourseContentDAO.addContent`; updated values visible on `/course-details`. | Pending local Tomcat 9 + MySQL run | **NOT TESTED** |
| **TC-14** | Admin delete course | Admin clicks `Delete` -> `Confirm` on a course row in `/admin/dashboard` | `POST /admin/course/delete` validates CSRF token, deletes course (and cascades enrollments/content via FK), redirects with confirmation. | Pending local Tomcat 9 + MySQL run | **NOT TESTED** |
| **TC-15** | Admin dashboard statistics & directories | Admin opens `/admin/dashboard` and switches between `Courses`, `Registered Students`, and `Enrollments` tabs | KPI cards accurately match DB `COUNT(*)` values; category bars render proportionally; all three management tables display live records. | Pending local Tomcat 9 + MySQL run | **NOT TESTED** |
| **TC-16** | Unauthorized access & privilege escalation prevention | (a) Unauthenticated user visits `/student/dashboard` or `/admin/dashboard`; (b) Student visits `/admin/dashboard`; (c) Public registration attempts `role=ADMIN` | (a) Redirected to `/login`; (b) `AuthFilter` returns HTTP `403` Access Denied; (c) `RegisterServlet` ignores `role` param and forces `STUDENT`. | Pending local Tomcat 9 + MySQL run | **NOT TESTED** |
| **TC-17** | Database connectivity & error handling | (a) Valid credentials in `db.properties`; (b) Temporarily stop MySQL or supply wrong password | (a) `DBConnection.testConnection()` returns `true` and pages load DB data; (b) App logs error server-side and shows user-friendly message/error page without leaking SQL credentials or stack traces. | Pending local Tomcat 9 + MySQL run | **NOT TESTED** |

---

## 4. Verification Performed in Build Environment

The following non-Tomcat checks were executed and verified directly during Review 2 development:

| Check | Scope | Result |
| :--- | :--- | :--- |
| **Static Java & SQL Schema Audit** | Verified all 21 Java classes (`model`, `dao`, `servlet`, `filter`, `util`), `@WebServlet` routes, JSP EL properties, and SQL column names against `database/lms_database.sql`. | Verified via automated audit script |
| **Client-Side JS Unit Tests** | Tested `Validators` in `src/main/webapp/js/main.js` (name, email, phone, password strength, URL scheme allowlist, course filter matching) using `node --test`. | Verified via `node --test` |
| **Responsive UI & Interactive Preview Check** | Verified rendered CSS3/HTML/JS layouts at desktop (`1440x900`) and mobile (`390x844`) viewports in headless Chromium via `playwright-cli`. | Verified via `playwright-cli` |

---

## 5. Pre-Demo Verification Checklist (Before Viva / Review 2)

1. Run `mysql -u root -p < database/lms_database.sql` and verify all 4 tables exist.
2. Update `src/main/resources/db.properties` with your MySQL password.
3. Run `mvn test` and confirm all JUnit 5 assertions pass.
4. Run `mvn clean package` and deploy `target/online-lms.war` to Apache Tomcat 9.
5. Execute TC-01 through TC-17 in the browser, capture live screenshots for Slides 5 & 6 of the presentation, and update each status in Section 3 above.
