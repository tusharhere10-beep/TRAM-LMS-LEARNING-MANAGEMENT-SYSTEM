package servlet;

import dao.CourseContentDAO;
import dao.CourseDAO;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Course;
import model.CourseContent;
import model.User;
import util.ValidationUtil;

/**
 * Handles Admin CRUD operations for Courses and Course Syllabus Modules.
 */
@WebServlet({
    "/admin/course/add",
    "/admin/course/edit",
    "/admin/course/delete",
    "/admin/course/content/add",
    "/admin/course/content/delete"
})
public class AdminCourseServlet extends HttpServlet {
    private final CourseDAO courseDAO = new CourseDAO();
    private final CourseContentDAO contentDAO = new CourseContentDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null || !user.isAdmin()) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        ValidationUtil.getOrCreateCsrfToken(session);

        String path = request.getServletPath();
        if ("/admin/course/edit".equals(path)) {
            int id = ValidationUtil.parsePositiveInt(request.getParameter("id"));
            Course course = (id > 0) ? courseDAO.getCourseById(id) : null;
            if (course == null) {
                String msg = URLEncoder.encode("Course not found.", StandardCharsets.UTF_8);
                response.sendRedirect(request.getContextPath() + "/admin/dashboard?error=" + msg);
                return;
            }
            List<CourseContent> syllabus = contentDAO.getContentByCourseId(id);
            request.setAttribute("course", course);
            request.setAttribute("syllabus", syllabus);
            request.setAttribute("formMode", "edit");
            request.getRequestDispatcher("/courseForm.jsp").forward(request, response);
        } else if ("/admin/course/add".equals(path)) {
            request.setAttribute("course", new Course());
            request.setAttribute("formMode", "add");
            request.getRequestDispatcher("/courseForm.jsp").forward(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/admin/dashboard");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null || !user.isAdmin()) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        if (!ValidationUtil.isValidCsrfToken(request)) {
            String msg = URLEncoder.encode("Invalid security token. Please refresh and try again.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/admin/dashboard?error=" + msg);
            return;
        }

        String path = request.getServletPath();
        switch (path) {
            case "/admin/course/add":
                handleAddCourse(request, response);
                break;
            case "/admin/course/edit":
                handleEditCourse(request, response);
                break;
            case "/admin/course/delete":
                handleDeleteCourse(request, response);
                break;
            case "/admin/course/content/add":
                handleAddContent(request, response);
                break;
            case "/admin/course/content/delete":
                handleDeleteContent(request, response);
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/admin/dashboard");
        }
    }

    private void handleAddCourse(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Course course = extractCourseFromRequest(request);
        String error = validateCourse(course);
        if (error != null) {
            request.setAttribute("errorMessage", error);
            request.setAttribute("course", course);
            request.setAttribute("formMode", "add");
            request.getRequestDispatcher("/courseForm.jsp").forward(request, response);
            return;
        }

        if (courseDAO.addCourse(course)) {
            String msg = URLEncoder.encode("Course \"" + course.getCourseName() + "\" added successfully.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/admin/dashboard?success=" + msg);
        } else {
            request.setAttribute("errorMessage", "Unable to add course due to a database error.");
            request.setAttribute("course", course);
            request.setAttribute("formMode", "add");
            request.getRequestDispatcher("/courseForm.jsp").forward(request, response);
        }
    }

    private void handleEditCourse(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = ValidationUtil.parsePositiveInt(request.getParameter("id"));
        if (id <= 0) {
            response.sendRedirect(request.getContextPath() + "/admin/dashboard?error=Invalid+course+ID.");
            return;
        }

        Course course = extractCourseFromRequest(request);
        course.setId(id);
        String error = validateCourse(course);
        if (error != null) {
            request.setAttribute("errorMessage", error);
            request.setAttribute("course", course);
            request.setAttribute("syllabus", contentDAO.getContentByCourseId(id));
            request.setAttribute("formMode", "edit");
            request.getRequestDispatcher("/courseForm.jsp").forward(request, response);
            return;
        }

        if (courseDAO.updateCourse(course)) {
            String msg = URLEncoder.encode("Course \"" + course.getCourseName() + "\" updated successfully.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/admin/dashboard?success=" + msg);
        } else {
            request.setAttribute("errorMessage", "Unable to update course. Please check the form and try again.");
            request.setAttribute("course", course);
            request.setAttribute("syllabus", contentDAO.getContentByCourseId(id));
            request.setAttribute("formMode", "edit");
            request.getRequestDispatcher("/courseForm.jsp").forward(request, response);
        }
    }

    private void handleDeleteCourse(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        int id = ValidationUtil.parsePositiveInt(request.getParameter("id"));
        if (id <= 0) {
            response.sendRedirect(request.getContextPath() + "/admin/dashboard?error=Invalid+course+ID.");
            return;
        }

        if (courseDAO.deleteCourse(id)) {
            String msg = URLEncoder.encode("Course deleted successfully.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/admin/dashboard?success=" + msg);
        } else {
            String msg = URLEncoder.encode("Course could not be deleted or was already removed.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/admin/dashboard?error=" + msg);
        }
    }

    private void handleAddContent(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        int courseId = ValidationUtil.parsePositiveInt(request.getParameter("courseId"));
        String topic = ValidationUtil.trimOrEmpty(request.getParameter("topic"));
        String description = ValidationUtil.trimOrEmpty(request.getParameter("contentDescription"));
        String resourceLink = ValidationUtil.trimOrEmpty(request.getParameter("resourceLink"));
        int order = ValidationUtil.parsePositiveInt(request.getParameter("moduleOrder"));
        if (order <= 0) order = 1;

        if (courseId <= 0 || !ValidationUtil.isNotBlank(topic) || !ValidationUtil.isNotBlank(description)) {
            String msg = URLEncoder.encode("Topic and module description are required.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/admin/course/edit?id=" + courseId + "&error=" + msg);
            return;
        }

        if (!ValidationUtil.isValidHttpUrl(resourceLink)) {
            String msg = URLEncoder.encode("Resource link must be a valid http:// or https:// URL.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/admin/course/edit?id=" + courseId + "&error=" + msg);
            return;
        }

        CourseContent content = new CourseContent(0, courseId, topic, description, resourceLink, order);
        if (contentDAO.addContent(content)) {
            String msg = URLEncoder.encode("Syllabus module added.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/admin/course/edit?id=" + courseId + "&success=" + msg);
        } else {
            String msg = URLEncoder.encode("Failed to add syllabus module.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/admin/course/edit?id=" + courseId + "&error=" + msg);
        }
    }

    private void handleDeleteContent(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        int courseId = ValidationUtil.parsePositiveInt(request.getParameter("courseId"));
        int contentId = ValidationUtil.parsePositiveInt(request.getParameter("contentId"));
        if (contentId > 0 && contentDAO.deleteContent(contentId)) {
            String msg = URLEncoder.encode("Syllabus module removed.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/admin/course/edit?id=" + courseId + "&success=" + msg);
        } else {
            String msg = URLEncoder.encode("Unable to remove syllabus module.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/admin/course/edit?id=" + courseId + "&error=" + msg);
        }
    }

    private Course extractCourseFromRequest(HttpServletRequest request) {
        Course course = new Course();
        course.setCourseName(ValidationUtil.trimOrEmpty(request.getParameter("courseName")));
        course.setDescription(ValidationUtil.trimOrEmpty(request.getParameter("description")));
        course.setInstructor(ValidationUtil.trimOrEmpty(request.getParameter("instructor")));
        course.setDuration(ValidationUtil.trimOrEmpty(request.getParameter("duration")));
        course.setCategory(ValidationUtil.trimOrEmpty(request.getParameter("category")));
        course.setLevel(ValidationUtil.sanitizeLevel(request.getParameter("level")));
        course.setStatus(ValidationUtil.sanitizeStatus(request.getParameter("status")));
        return course;
    }

    private String validateCourse(Course course) {
        if (!ValidationUtil.isNotBlank(course.getCourseName()) || course.getCourseName().length() > 150) {
            return "Course name is required (maximum 150 characters).";
        }
        if (!ValidationUtil.isNotBlank(course.getInstructor()) || course.getInstructor().length() > 100) {
            return "Instructor name is required (maximum 100 characters).";
        }
        if (!ValidationUtil.isNotBlank(course.getCategory()) || course.getCategory().length() > 60) {
            return "Course category is required (maximum 60 characters).";
        }
        if (!ValidationUtil.isNotBlank(course.getDuration()) || course.getDuration().length() > 50) {
            return "Course duration is required (for example, 8 Weeks).";
        }
        if (!ValidationUtil.isNotBlank(course.getDescription()) || course.getDescription().length() < 20) {
            return "Course description must be at least 20 characters long.";
        }
        return null;
    }
}
