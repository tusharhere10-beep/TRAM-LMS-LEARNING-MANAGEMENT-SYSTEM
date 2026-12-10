package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.Enrollment;
import util.DBConnection;

/**
 * Data Access Object for student enrollments, duplicate checks, and progress tracking.
 */
public class EnrollmentDAO {
    private static final Logger LOGGER = Logger.getLogger(EnrollmentDAO.class.getName());

    /**
     * Checks at application level whether a student is already enrolled in a course.
     */
    public boolean isAlreadyEnrolled(int studentId, int courseId) {
        String sql = "SELECT 1 FROM enrollments WHERE student_id = ? AND course_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error checking enrollment existence.", e);
            return false;
        }
    }

    /**
     * Enrolls a student in a course. Protected at both application level and via
     * MySQL UNIQUE(student_id, course_id) constraint.
     */
    public boolean enrollStudent(int studentId, int courseId) {
        if (isAlreadyEnrolled(studentId, courseId)) {
            return false;
        }
        String sql = "INSERT INTO enrollments (student_id, course_id, progress) VALUES (?, ?, 0)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            // SQLState 23000 covers integrity/unique constraint violation on concurrent requests
            if ("23000".equals(e.getSQLState())) {
                LOGGER.info("Duplicate enrollment blocked by database constraint for student " + studentId + ", course " + courseId);
                return false;
            }
            LOGGER.log(Level.SEVERE, "Error enrolling student " + studentId + " in course " + courseId, e);
            return false;
        }
    }

    /**
     * Fetches a specific enrollment record for a student and course, or null if not enrolled.
     */
    public Enrollment getEnrollment(int studentId, int courseId) {
        String sql = "SELECT e.id, e.student_id, e.course_id, e.enrollment_date, e.progress, "
                + "c.course_name, c.instructor, c.category, c.duration, c.level "
                + "FROM enrollments e "
                + "JOIN courses c ON e.course_id = c.id "
                + "WHERE e.student_id = ? AND e.course_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Enrollment en = new Enrollment(
                            rs.getInt("id"),
                            rs.getInt("student_id"),
                            rs.getInt("course_id"),
                            rs.getTimestamp("enrollment_date"),
                            rs.getInt("progress")
                    );
                    en.setCourseName(rs.getString("course_name"));
                    en.setInstructor(rs.getString("instructor"));
                    en.setCategory(rs.getString("category"));
                    en.setDuration(rs.getString("duration"));
                    en.setCourseLevel(rs.getString("level"));
                    return en;
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching enrollment record.", e);
        }
        return null;
    }

    /**
     * Fetches all enrolled courses for a specific student ordered by most recent enrollment.
     */
    public List<Enrollment> getEnrollmentsByStudent(int studentId) {
        List<Enrollment> list = new ArrayList<>();
        String sql = "SELECT e.id, e.student_id, e.course_id, e.enrollment_date, e.progress, "
                + "c.course_name, c.instructor, c.category, c.duration, c.level "
                + "FROM enrollments e "
                + "JOIN courses c ON e.course_id = c.id "
                + "WHERE e.student_id = ? "
                + "ORDER BY e.enrollment_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Enrollment en = new Enrollment(
                            rs.getInt("id"),
                            rs.getInt("student_id"),
                            rs.getInt("course_id"),
                            rs.getTimestamp("enrollment_date"),
                            rs.getInt("progress")
                    );
                    en.setCourseName(rs.getString("course_name"));
                    en.setInstructor(rs.getString("instructor"));
                    en.setCategory(rs.getString("category"));
                    en.setDuration(rs.getString("duration"));
                    en.setCourseLevel(rs.getString("level"));
                    list.add(en);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching enrollments for student: " + studentId, e);
        }
        return list;
    }

    /**
     * Fetches all student enrollments across the platform for the Admin dashboard.
     */
    public List<Enrollment> getAllEnrollments() {
        List<Enrollment> list = new ArrayList<>();
        String sql = "SELECT e.id, e.student_id, e.course_id, e.enrollment_date, e.progress, "
                + "u.name AS student_name, u.email AS student_email, "
                + "c.course_name, c.instructor, c.category, c.duration, c.level "
                + "FROM enrollments e "
                + "JOIN users u ON e.student_id = u.id "
                + "JOIN courses c ON e.course_id = c.id "
                + "ORDER BY e.enrollment_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Enrollment en = new Enrollment(
                        rs.getInt("id"),
                        rs.getInt("student_id"),
                        rs.getInt("course_id"),
                        rs.getTimestamp("enrollment_date"),
                        rs.getInt("progress")
                );
                en.setStudentName(rs.getString("student_name"));
                en.setStudentEmail(rs.getString("student_email"));
                en.setCourseName(rs.getString("course_name"));
                en.setInstructor(rs.getString("instructor"));
                en.setCategory(rs.getString("category"));
                en.setDuration(rs.getString("duration"));
                en.setCourseLevel(rs.getString("level"));
                list.add(en);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching all enrollments.", e);
        }
        return list;
    }

    /**
     * Updates a student's progress percentage (clamped between 0 and 100).
     */
    public boolean updateProgress(int studentId, int courseId, int newProgress) {
        int clamped = Math.max(0, Math.min(100, newProgress));
        String sql = "UPDATE enrollments SET progress = ? WHERE student_id = ? AND course_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, clamped);
            ps.setInt(2, studentId);
            ps.setInt(3, courseId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating progress for student " + studentId, e);
            return false;
        }
    }

    public int getTotalEnrollmentsCount() {
        String sql = "SELECT COUNT(*) FROM enrollments";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error counting total enrollments.", e);
        }
        return 0;
    }

    public int getCompletedEnrollmentsCount() {
        String sql = "SELECT COUNT(*) FROM enrollments WHERE progress = 100";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error counting completed enrollments.", e);
        }
        return 0;
    }

    public int getAverageProgressOverall() {
        String sql = "SELECT COALESCE(ROUND(AVG(progress)), 0) FROM enrollments";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error calculating average progress.", e);
        }
        return 0;
    }
}