-- ============================================================================
-- Online Learning Management System (Online LMS) - MySQL Database Schema
-- Review 2 Upgraded Schema (Normalized, Indexed, with Integrity Constraints)
-- Compatible with MySQL 8.0+
-- ============================================================================

CREATE DATABASE IF NOT EXISTS lms_database
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE lms_database;

-- ----------------------------------------------------------------------------
-- 1. USERS TABLE (Stores Students and Administrators)
-- Note: Passwords are stored as salted PBKDF2-HMAC-SHA256 hashes (iterations:salt:hash)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'STUDENT',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_user_role CHECK (role IN ('STUDENT', 'ADMIN'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 2. COURSES TABLE (Course Catalog Managed by Admins)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS courses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    course_name VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    instructor VARCHAR(100) NOT NULL,
    duration VARCHAR(50) NOT NULL,
    category VARCHAR(60) NOT NULL,
    level VARCHAR(30) NOT NULL DEFAULT 'Beginner',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_course_level CHECK (level IN ('Beginner', 'Intermediate', 'Advanced')),
    CONSTRAINT chk_course_status CHECK (status IN ('ACTIVE', 'UPCOMING', 'ARCHIVED')),
    INDEX idx_courses_category (category),
    INDEX idx_courses_status (status),
    INDEX idx_courses_name (course_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 3. ENROLLMENTS TABLE (Student-to-Course Enrollment & Progress Tracking)
-- Unique constraint prevents duplicate enrollment at the database level.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS enrollments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    course_id INT NOT NULL,
    enrollment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    progress INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_enrollments_student
        FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_enrollments_course
        FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    CONSTRAINT unique_student_course UNIQUE (student_id, course_id),
    CONSTRAINT chk_enrollment_progress CHECK (progress >= 0 AND progress <= 100),
    INDEX idx_enrollments_student (student_id),
    INDEX idx_enrollments_course (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 4. COURSE_CONTENT TABLE (Structured Syllabus Topics & Study Resources)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS course_content (
    id INT AUTO_INCREMENT PRIMARY KEY,
    course_id INT NOT NULL,
    topic VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    resource_link VARCHAR(255) NOT NULL,
    module_order INT NOT NULL DEFAULT 1,
    CONSTRAINT fk_content_course
        FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    INDEX idx_content_course (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- MIGRATION HELPERS (Safe to ignore on fresh databases; useful if upgrading
-- an existing Review 1 lms_database instance)
-- ============================================================================
-- ALTER TABLE users MODIFY COLUMN password VARCHAR(255) NOT NULL;
-- ALTER TABLE courses ADD COLUMN level VARCHAR(30) NOT NULL DEFAULT 'Beginner';
-- ALTER TABLE courses ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE';
-- ALTER TABLE course_content ADD COLUMN module_order INT NOT NULL DEFAULT 1;

-- ============================================================================
-- SAMPLE COURSE CATALOG DATA (Optional Seed Data for Demo & Testing)
-- Note: No hardcoded Admin or Student passwords are inserted here.
-- To create your first Admin account securely, launch the app and visit:
--   http://localhost:8080/online-lms/setup-admin
-- ============================================================================
INSERT INTO courses (id, course_name, description, instructor, duration, category, level, status)
SELECT 1, 'Core Java & Object-Oriented Programming',
       'Master Java fundamentals, OOP principles, collections framework, exception handling, and multithreading with hands-on console and web exercises.',
       'Prof. R. K. Sharma', '8 Weeks', 'Programming', 'Beginner', 'ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM courses WHERE id = 1);

INSERT INTO courses (id, course_name, description, instructor, duration, category, level, status)
SELECT 2, 'Java Web Development with Servlets & JSP',
       'Build dynamic MVC web applications using Java Servlets, JSP, JSTL, session tracking, security filters, and Apache Tomcat deployment.',
       'Dr. Meera Nair', '10 Weeks', 'Web Development', 'Intermediate', 'ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM courses WHERE id = 2);

INSERT INTO courses (id, course_name, description, instructor, duration, category, level, status)
SELECT 3, 'Database Management Systems & JDBC',
       'Design normalized relational schemas in MySQL, write optimized SQL joins, enforce referential integrity, and integrate JDBC PreparedStatements.',
       'Prof. Vikram Deshmukh', '6 Weeks', 'Database', 'Beginner', 'ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM courses WHERE id = 3);

INSERT INTO courses (id, course_name, description, instructor, duration, category, level, status)
SELECT 4, 'Data Structures & Algorithms in Java',
       'Strengthen problem-solving skills with arrays, linked lists, trees, graphs, dynamic programming, and asymptotic complexity analysis.',
       'Dr. Ananya Sen', '12 Weeks', 'Algorithms', 'Intermediate', 'ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM courses WHERE id = 4);

INSERT INTO courses (id, course_name, description, instructor, duration, category, level, status)
SELECT 5, 'Computer Networks & Web Security',
       'Explore HTTP/HTTPS, TCP/IP fundamentals, authentication architecture, password hashing, CSRF defense, and secure session design.',
       'Prof. Arjun Kulkarni', '8 Weeks', 'Security', 'Advanced', 'ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM courses WHERE id = 5);

INSERT INTO courses (id, course_name, description, instructor, duration, category, level, status)
SELECT 6, 'Cloud Deployment & DevOps Foundations',
       'Learn Maven build lifecycles, WAR packaging, Linux server administration, and production deployment checklists for Java applications.',
       'Dr. Priya Verma', '6 Weeks', 'DevOps', 'Intermediate', 'UPCOMING'
WHERE NOT EXISTS (SELECT 1 FROM courses WHERE id = 6);

-- Sample Course Syllabus Modules
INSERT INTO course_content (id, course_id, topic, description, resource_link, module_order)
SELECT 1, 1, 'JVM Architecture & Java Syntax', 'Understand bytecode compilation, JDK vs JRE, data types, and control flow.', 'https://docs.oracle.com/javase/tutorial/java/nutsandbolts/', 1
WHERE NOT EXISTS (SELECT 1 FROM course_content WHERE id = 1);

INSERT INTO course_content (id, course_id, topic, description, resource_link, module_order)
SELECT 2, 1, 'Encapsulation, Inheritance & Polymorphism', 'Apply real-world OOP class hierarchies, interfaces, and method overriding.', 'https://docs.oracle.com/javase/tutorial/java/concepts/', 2
WHERE NOT EXISTS (SELECT 1 FROM course_content WHERE id = 2);

INSERT INTO course_content (id, course_id, topic, description, resource_link, module_order)
SELECT 3, 1, 'Collections Framework & Generics', 'Work effectively with ArrayList, HashMap, Set, and type-safe generics.', 'https://docs.oracle.com/javase/tutorial/collections/', 3
WHERE NOT EXISTS (SELECT 1 FROM course_content WHERE id = 3);

INSERT INTO course_content (id, course_id, topic, description, resource_link, module_order)
SELECT 4, 2, 'Servlet Lifecycle & HTTP Methods', 'Handle GET/POST requests, request dispatching, and PRG redirect patterns.', 'https://jakarta.ee/specifications/servlet/', 1
WHERE NOT EXISTS (SELECT 1 FROM course_content WHERE id = 4);

INSERT INTO course_content (id, course_id, topic, description, resource_link, module_order)
SELECT 5, 2, 'JSP, Expression Language & JSTL', 'Separate business logic from presentation using JSTL core tags and clean views.', 'https://javaee.github.io/tutorial/jsf-el.html', 2
WHERE NOT EXISTS (SELECT 1 FROM course_content WHERE id = 5);

INSERT INTO course_content (id, course_id, topic, description, resource_link, module_order)
SELECT 6, 3, 'Normalization & ER Modeling', 'Transform requirements into 1NF, 2NF, and 3NF relational tables with foreign keys.', 'https://dev.mysql.com/doc/refman/8.0/en/innodb-foreign-key-constraints.html', 1
WHERE NOT EXISTS (SELECT 1 FROM course_content WHERE id = 6);

INSERT INTO course_content (id, course_id, topic, description, resource_link, module_order)
SELECT 7, 3, 'JDBC PreparedStatement & Transactions', 'Prevent SQL injection and manage resources safely with try-with-resources.', 'https://docs.oracle.com/javase/tutorial/jdbc/basics/prepared.html', 2
WHERE NOT EXISTS (SELECT 1 FROM course_content WHERE id = 7);