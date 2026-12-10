package servlet;

import dao.CourseDAO;
import dao.EnrollmentDAO;
import dao.UserDAO;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Course;

/**
 * Landing page controller loading featured courses and live platform counts.
 */
@WebServlet({"/home", "/index"})
public class HomeServlet extends HttpServlet {
    private final CourseDAO courseDAO = new CourseDAO();
    private final UserDAO userDAO = new UserDAO();
    private final EnrollmentDAO enrollmentDAO = new EnrollmentDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Course> featuredCourses = courseDAO.getFeaturedCourses(6);
        List<String> categories = courseDAO.getAllCategories();

        request.setAttribute("featuredCourses", featuredCourses);
        request.setAttribute("categories", categories);
        request.setAttribute("totalCourses", courseDAO.getTotalCoursesCount());
        request.setAttribute("totalStudents", userDAO.getTotalStudentsCount());
        request.setAttribute("totalEnrollments", enrollmentDAO.getTotalEnrollmentsCount());
        request.setAttribute("needsAdminSetup", userDAO.getTotalAdminsCount() == 0);

        request.getRequestDispatcher("/index.jsp").forward(request, response);
    }
}
