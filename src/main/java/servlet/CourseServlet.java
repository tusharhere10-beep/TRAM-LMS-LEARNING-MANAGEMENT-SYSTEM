package servlet;

import dao.CourseContentDAO;
import dao.CourseDAO;
import dao.EnrollmentDAO;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Course;
import model.CourseContent;
import model.Enrollment;
import model.User;
import util.ValidationUtil;

/**
 * Handles public & student course browsing, search, category/level filtering, and course details.
 */
@WebServlet({"/courses", "/course-details"})
public class CourseServlet extends HttpServlet {
    private final CourseDAO courseDAO = new CourseDAO();
    private final CourseContentDAO contentDAO = new CourseContentDAO();
    private final EnrollmentDAO enrollmentDAO = new EnrollmentDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String servletPath = request.getServletPath();
        if ("/course-details".equals(servletPath)) {
            handleCourseDetails(request, response);
        } else {
            handleCourseCatalog(request, response);
        }
    }

    private void handleCourseCatalog(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String keyword = ValidationUtil.trimOrEmpty(request.getParameter("q"));
        String category = ValidationUtil.trimOrEmpty(request.getParameter("category"));
        String level = ValidationUtil.trimOrEmpty(request.getParameter("level"));

        List<Course> courses = courseDAO.searchCourses(keyword, category, level);
        List<String> categories = courseDAO.getAllCategories();

        // Mark already-enrolled courses for logged-in students
        Set<Integer> enrolledCourseIds = new HashSet<>();
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("user") instanceof User) {
            User user = (User) session.getAttribute("user");
            if (user.isStudent()) {
                for (Enrollment en : enrollmentDAO.getEnrollmentsByStudent(user.getId())) {
                    enrolledCourseIds.add(en.getCourseId());
                }
            }
            ValidationUtil.getOrCreateCsrfToken(session);
        }

        request.setAttribute("courses", courses);
        request.setAttribute("categories", categories);
        request.setAttribute("enrolledCourseIds", enrolledCourseIds);
        request.setAttribute("searchQuery", keyword);
        request.setAttribute("selectedCategory", category);
        request.setAttribute("selectedLevel", level);

        request.getRequestDispatcher("/courses.jsp").forward(request, response);
    }

    private void handleCourseDetails(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int courseId = ValidationUtil.parsePositiveInt(request.getParameter("id"));
        if (courseId <= 0) {
            request.setAttribute("errorCode", 404);
            request.setAttribute("errorTitle", "Course Not Found");
            request.setAttribute("errorMessage", "The requested course identifier is invalid.");
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            request.getRequestDispatcher("/error.jsp").forward(request, response);
            return;
        }

        Course course = courseDAO.getCourseById(courseId);
        if (course == null) {
            request.setAttribute("errorCode", 404);
            request.setAttribute("errorTitle", "Course Not Found");
            request.setAttribute("errorMessage", "This course may have been removed or is no longer available.");
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            request.getRequestDispatcher("/error.jsp").forward(request, response);
            return;
        }

        List<CourseContent> syllabus = contentDAO.getContentByCourseId(courseId);
        Enrollment studentEnrollment = null;

        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("user") instanceof User) {
            User user = (User) session.getAttribute("user");
            if (user.isStudent()) {
                studentEnrollment = enrollmentDAO.getEnrollment(user.getId(), courseId);
            }
            ValidationUtil.getOrCreateCsrfToken(session);
        }

        request.setAttribute("course", course);
        request.setAttribute("syllabus", syllabus);
        request.setAttribute("enrollment", studentEnrollment);

        request.getRequestDispatcher("/courseDetails.jsp").forward(request, response);
    }
}
