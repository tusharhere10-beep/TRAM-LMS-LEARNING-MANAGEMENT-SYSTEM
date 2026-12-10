package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.Course;
import util.DBConnection;

/**
 * Data Access Object for Course catalog CRUD, search, category filtering, and analytics.
 */
public class CourseDAO {
    private static final Logger LOGGER = Logger.getLogger(CourseDAO.class.getName());

    private Course mapRow(ResultSet rs) throws SQLException {
        Course course = new Course(
                rs.getInt("id"),
                rs.getString("course_name"),
                rs.getString("description"),
                rs.getString("instructor"),
                rs.getString("duration"),
                rs.getString("category"),
                rs.getString("level"),
                rs.getString("status")
        );
        course.setCreatedAt(rs.getTimestamp("created_at"));
        course.setEnrolledCount(rs.getInt("enrolled_count"));
        return course;
    }

    /**
     * Retrieves all courses ordered newest-first with live enrollment counts.
     */
    public List<Course> getAllCourses() {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT c.id, c.course_name, c.description, c.instructor, c.duration, "
                + "c.category, c.level, c.status, c.created_at, COUNT(e.id) AS enrolled_count "
                + "FROM courses c "
                + "LEFT JOIN enrollments e ON c.id = e.course_id "
                + "GROUP BY c.id, c.course_name, c.description, c.instructor, c.duration, "
                + "c.category, c.level, c.status, c.created_at "
                + "ORDER BY c.id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching all courses.", e);
        }
        return list;
    }

    /**
     * Retrieves a limited list of active featured courses for the landing page.
     */
    public List<Course> getFeaturedCourses(int limit) {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT c.id, c.course_name, c.description, c.instructor, c.duration, "
                + "c.category, c.level, c.status, c.created_at, COUNT(e.id) AS enrolled_count "
                + "FROM courses c "
                + "LEFT JOIN enrollments e ON c.id = e.course_id "
                + "WHERE c.status IN ('ACTIVE', 'UPCOMING') "
                + "GROUP BY c.id, c.course_name, c.description, c.instructor, c.duration, "
                + "c.category, c.level, c.status, c.created_at "
                + "ORDER BY FIELD(c.status, 'ACTIVE', 'UPCOMING'), c.id ASC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Math.max(1, limit));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching featured courses.", e);
        }
        return list;
    }

    /**
     * Searches courses by keyword (name, instructor, category, description), category, and difficulty level.
     */
    public List<Course> searchCourses(String keyword, String category, String level) {
        List<Course> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT c.id, c.course_name, c.description, c.instructor, c.duration, "
                + "c.category, c.level, c.status, c.created_at, COUNT(e.id) AS enrolled_count "
                + "FROM courses c "
                + "LEFT JOIN enrollments e ON c.id = e.course_id "
                + "WHERE c.status != 'ARCHIVED' "
        );
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (LOWER(c.course_name) LIKE LOWER(?) "
                    + "OR LOWER(c.category) LIKE LOWER(?) "
                    + "OR LOWER(c.instructor) LIKE LOWER(?) "
                    + "OR LOWER(c.description) LIKE LOWER(?)) ");
            String pattern = "%" + keyword.trim() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }

        if (category != null && !category.trim().isEmpty() && !"ALL".equalsIgnoreCase(category.trim())) {
            sql.append("AND LOWER(c.category) = LOWER(?) ");
            params.add(category.trim());
        }

        if (level != null && !level.trim().isEmpty() && !"ALL".equalsIgnoreCase(level.trim())) {
            sql.append("AND LOWER(c.level) = LOWER(?) ");
            params.add(level.trim());
        }

        sql.append("GROUP BY c.id, c.course_name, c.description, c.instructor, c.duration, "
                + "c.category, c.level, c.status, c.created_at "
                + "ORDER BY FIELD(c.status, 'ACTIVE', 'UPCOMING'), c.id DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error searching courses.", e);
        }
        return list;
    }

    /**
     * Fetches a single course by ID along with its live enrollment count.
     */
    public Course getCourseById(int id) {
        String sql = "SELECT c.id, c.course_name, c.description, c.instructor, c.duration, "
                + "c.category, c.level, c.status, c.created_at, COUNT(e.id) AS enrolled_count "
                + "FROM courses c "
                + "LEFT JOIN enrollments e ON c.id = e.course_id "
                + "WHERE c.id = ? "
                + "GROUP BY c.id, c.course_name, c.description, c.instructor, c.duration, "
                + "c.category, c.level, c.status, c.created_at";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching course by ID: " + id, e);
        }
        return null;
    }

    /**
     * Returns sorted distinct categories for catalog filtering.
     */
    public List<String> getAllCategories() {
        List<String> categories = new ArrayList<>();
        String sql = "SELECT DISTINCT category FROM courses WHERE status != 'ARCHIVED' ORDER BY category ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                categories.add(rs.getString("category"));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching distinct categories.", e);
        }
        return categories;
    }

    /**
     * Returns category-wise course counts for Admin dashboard analytics.
     */
    public Map<String, Integer> getCourseCountByCategory() {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT category, COUNT(*) AS cnt FROM courses GROUP BY category ORDER BY cnt DESC, category ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("category"), rs.getInt("cnt"));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching category analytics.", e);
        }
        return map;
    }

    public boolean addCourse(Course course) {
        String sql = "INSERT INTO courses (course_name, description, instructor, duration, category, level, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, course.getCourseName());
            ps.setString(2, course.getDescription());
            ps.setString(3, course.getInstructor());
            ps.setString(4, course.getDuration());
            ps.setString(5, course.getCategory());
            ps.setString(6, course.getLevel());
            ps.setString(7, course.getStatus());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error adding course: " + course.getCourseName(), e);
            return false;
        }
    }

    public boolean updateCourse(Course course) {
        String sql = "UPDATE courses SET course_name = ?, description = ?, instructor = ?, "
                + "duration = ?, category = ?, level = ?, status = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, course.getCourseName());
            ps.setString(2, course.getDescription());
            ps.setString(3, course.getInstructor());
            ps.setString(4, course.getDuration());
            ps.setString(5, course.getCategory());
            ps.setString(6, course.getLevel());
            ps.setString(7, course.getStatus());
            ps.setInt(8, course.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating course ID: " + course.getId(), e);
            return false;
        }
    }

    public boolean deleteCourse(int id) {
        String sql = "DELETE FROM courses WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting course ID: " + id, e);
            return false;
        }
    }

    public int getTotalCoursesCount() {
        String sql = "SELECT COUNT(*) FROM courses";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error counting total courses.", e);
        }
        return 0;
    }

    public int getActiveCoursesCount() {
        String sql = "SELECT COUNT(*) FROM courses WHERE status = 'ACTIVE'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error counting active courses.", e);
        }
        return 0;
    }
}