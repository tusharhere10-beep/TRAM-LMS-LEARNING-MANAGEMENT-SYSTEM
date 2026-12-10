package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.Admin;
import model.Student;
import model.User;
import util.DBConnection;
import util.PasswordUtil;

/**
 * Data Access Object for User, Student, and Admin database operations.
 * All queries use PreparedStatement and PBKDF2 password hashing.
 */
public class UserDAO {
    private static final Logger LOGGER = Logger.getLogger(UserDAO.class.getName());

    /**
     * Registers a new user with a salted PBKDF2 password hash.
     */
    public boolean registerUser(User user) {
        String sql = "INSERT INTO users (name, email, password, phone, role) VALUES (?, ?, ?, ?, ?)";
        String hashedPassword = PasswordUtil.hashPassword(user.getPassword());

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail().toLowerCase());
            ps.setString(3, hashedPassword);
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getRole());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error registering user with email: " + user.getEmail(), e);
            return false;
        }
    }

    /**
     * Authenticates a user by email and plaintext password verified against the stored PBKDF2 hash.
     * Returned User instance intentionally omits the password hash before session storage.
     */
    public User loginUser(String email, String plainPassword) {
        if (email == null || plainPassword == null) {
            return null;
        }
        String sql = "SELECT id, name, email, password, phone, role, created_at FROM users WHERE LOWER(email) = LOWER(?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password");
                    if (!PasswordUtil.verifyPassword(plainPassword, storedHash)) {
                        return null;
                    }
                    String role = rs.getString("role");
                    User authenticatedUser;
                    if ("ADMIN".equalsIgnoreCase(role)) {
                        authenticatedUser = new Admin(
                                rs.getInt("id"),
                                rs.getString("name"),
                                rs.getString("email"),
                                "",
                                rs.getString("phone")
                        );
                    } else {
                        authenticatedUser = new Student(
                                rs.getInt("id"),
                                rs.getString("name"),
                                rs.getString("email"),
                                "",
                                rs.getString("phone")
                        );
                    }
                    authenticatedUser.setCreatedAt(rs.getTimestamp("created_at"));
                    return authenticatedUser;
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database error during login lookup.", e);
        }
        return null;
    }

    /**
     * Checks whether an email address is already registered (case-insensitive).
     */
    public boolean isEmailRegistered(String email) {
        String sql = "SELECT 1 FROM users WHERE LOWER(email) = LOWER(?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error checking email uniqueness.", e);
            return false;
        }
    }

    /**
     * Fetches all registered students along with enrollment count and average progress.
     */
    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT u.id, u.name, u.email, u.phone, u.created_at, "
                + "COUNT(e.id) AS enroll_count, "
                + "COALESCE(ROUND(AVG(e.progress)), 0) AS avg_progress "
                + "FROM users u "
                + "LEFT JOIN enrollments e ON u.id = e.student_id "
                + "WHERE u.role = 'STUDENT' "
                + "GROUP BY u.id, u.name, u.email, u.phone, u.created_at "
                + "ORDER BY u.id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Student s = new Student(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        "",
                        rs.getString("phone")
                );
                s.setCreatedAt(rs.getTimestamp("created_at"));
                s.setEnrolledCoursesCount(rs.getInt("enroll_count"));
                s.setAverageProgress(rs.getInt("avg_progress"));
                list.add(s);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading student list.", e);
        }
        return list;
    }

    /**
     * Counts total registered student accounts.
     */
    public int getTotalStudentsCount() {
        return getCountByRole("STUDENT");
    }

    /**
     * Counts total administrator accounts (used by first-time admin setup gate).
     */
    public int getTotalAdminsCount() {
        return getCountByRole("ADMIN");
    }

    private int getCountByRole(String role) {
        String sql = "SELECT COUNT(*) FROM users WHERE role = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, role);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error counting users for role: " + role, e);
        }
        return 0;
    }
}