package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.CourseContent;
import util.DBConnection;

/**
 * Data Access Object for managing structured syllabus modules (course_content table).
 */
public class CourseContentDAO {
    private static final Logger LOGGER = Logger.getLogger(CourseContentDAO.class.getName());

    public List<CourseContent> getContentByCourseId(int courseId) {
        List<CourseContent> list = new ArrayList<>();
        String sql = "SELECT id, course_id, topic, description, resource_link, module_order "
                + "FROM course_content WHERE course_id = ? ORDER BY module_order ASC, id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new CourseContent(
                            rs.getInt("id"),
                            rs.getInt("course_id"),
                            rs.getString("topic"),
                            rs.getString("description"),
                            rs.getString("resource_link"),
                            rs.getInt("module_order")
                    ));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching course content for course ID: " + courseId, e);
        }
        return list;
    }

    public boolean addContent(CourseContent content) {
        String sql = "INSERT INTO course_content (course_id, topic, description, resource_link, module_order) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, content.getCourseId());
            ps.setString(2, content.getTopic());
            ps.setString(3, content.getDescription());
            ps.setString(4, content.getResourceLink());
            ps.setInt(5, Math.max(1, content.getModuleOrder()));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error adding course content.", e);
            return false;
        }
    }

    public boolean deleteContent(int contentId) {
        String sql = "DELETE FROM course_content WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, contentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting course content ID: " + contentId, e);
            return false;
        }
    }
}
