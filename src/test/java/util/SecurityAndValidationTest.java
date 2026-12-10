package util;

import static org.junit.jupiter.api.Assertions.*;

import model.Admin;
import model.Course;
import model.Enrollment;
import model.Student;
import model.User;
import org.junit.jupiter.api.Test;

/**
 * Automated JUnit 5 unit tests verifying security utilities, input validation,
 * and domain model behavior without requiring a live MySQL instance.
 */
public class SecurityAndValidationTest {

    @Test
    void testPasswordHashingAndVerification() {
        String raw = "SecurePass123";
        String hash1 = PasswordUtil.hashPassword(raw);
        String hash2 = PasswordUtil.hashPassword(raw);

        assertNotNull(hash1);
        assertNotEquals(raw, hash1, "Password must never be stored in plaintext");
        assertNotEquals(hash1, hash2, "Each hash must use a unique random salt");
        assertTrue(PasswordUtil.verifyPassword(raw, hash1));
        assertFalse(PasswordUtil.verifyPassword("WrongPass123", hash1));
        assertFalse(PasswordUtil.verifyPassword("", hash1));
        assertFalse(PasswordUtil.verifyPassword(raw, "malformed-hash"));
    }

    @Test
    void testEmailAndPhoneValidation() {
        assertTrue(ValidationUtil.isValidEmail("student@college.edu"));
        assertTrue(ValidationUtil.isValidEmail("ananya.sen+lms@university.ac.in"));
        assertFalse(ValidationUtil.isValidEmail("not-an-email"));
        assertFalse(ValidationUtil.isValidEmail(""));
        assertFalse(ValidationUtil.isValidEmail(null));

        assertTrue(ValidationUtil.isValidPhone("+91 98765 43210"));
        assertTrue(ValidationUtil.isValidPhone("9876543210"));
        assertFalse(ValidationUtil.isValidPhone("123"));
        assertFalse(ValidationUtil.isValidPhone("abc-def-ghij"));
    }

    @Test
    void testPasswordStrengthValidation() {
        assertTrue(ValidationUtil.isStrongPassword("Campus2026"));
        assertFalse(ValidationUtil.isStrongPassword("short1"));
        assertFalse(ValidationUtil.isStrongPassword("onlyletters"));
        assertFalse(ValidationUtil.isStrongPassword("123456789"));
        assertFalse(ValidationUtil.isStrongPassword(null));
    }

    @Test
    void testUrlValidationBlocksUnsafeSchemes() {
        assertTrue(ValidationUtil.isValidHttpUrl("https://docs.oracle.com/javase/"));
        assertTrue(ValidationUtil.isValidHttpUrl("http://localhost:8080/resource"));
        assertFalse(ValidationUtil.isValidHttpUrl("javascript:alert(1)"));
        assertFalse(ValidationUtil.isValidHttpUrl("data:text/html,<script>alert(1)</script>"));
    }

    @Test
    void testSafeNumberParsing() {
        assertEquals(42, ValidationUtil.parsePositiveInt("42"));
        assertEquals(-1, ValidationUtil.parsePositiveInt("0"));
        assertEquals(-1, ValidationUtil.parsePositiveInt("-5"));
        assertEquals(-1, ValidationUtil.parsePositiveInt("abc"));

        assertEquals(0, ValidationUtil.parseProgress("0"));
        assertEquals(75, ValidationUtil.parseProgress("75"));
        assertEquals(100, ValidationUtil.parseProgress("100"));
        assertEquals(-1, ValidationUtil.parseProgress("120"));
        assertEquals(-1, ValidationUtil.parseProgress("-10"));
    }

    @Test
    void testDomainModelsAndPolymorphism() {
        User student = new Student(1, "Aarav Patel", "aarav@college.edu", "", "9876543210");
        User admin = new Admin(2, "Dr. Meera Nair", "admin@college.edu", "", "9876500000");

        assertTrue(student.isStudent());
        assertFalse(student.isAdmin());
        assertTrue(admin.isAdmin());
        assertFalse(admin.isStudent());
        assertTrue(student.getRoleDescription().contains("Student Learner"));
        assertTrue(admin.getRoleDescription().contains("System Administrator"));

        Course active = new Course(1, "Core Java", "Description here", "Prof. Sharma", "8 Weeks", "Programming", "Beginner", "ACTIVE");
        Course upcoming = new Course(2, "DevOps", "Description here", "Dr. Verma", "6 Weeks", "DevOps", "Intermediate", "UPCOMING");
        assertTrue(active.isEnrollable());
        assertFalse(upcoming.isEnrollable());

        Enrollment en = new Enrollment();
        en.setProgress(0);
        assertEquals("Not Started", en.getStatusLabel());
        en.setProgress(50);
        assertEquals("In Progress", en.getStatusLabel());
        en.setProgress(100);
        assertEquals("Completed", en.getStatusLabel());
    }
}
