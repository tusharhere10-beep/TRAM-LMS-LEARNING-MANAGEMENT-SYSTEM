package servlet;

import dao.CourseDAO;
import dao.EnrollmentDAO;
import dao.UserDAO;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Course;
import model.Enrollment;
import model.Student;
import model.User;
import util.ValidationUtil;

/**
 * MVC controller for the Administrator Dashboard.
 * Loads platform KPIs, category analytics, courses, registered students, and enrollments.
 */
@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {
    private final CourseDAO courseDAO = new CourseDAO();
    private final UserDAO userDAO = new UserDAO();
    private final EnrollmentDAO enrollmentDAO = new EnrollmentDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null || !user.isAdmin()) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        List<Course> courses = courseDAO.getAllCourses();
        List<Student> students = userDAO.getAllStudents();
        List<Enrollment> enrollments = enrollmentDAO.getAllEnrollments();
        Map<String, Integer> categoryStats = courseDAO.getCourseCountByCategory();

        int totalCourses = courseDAO.getTotalCoursesCount();
        int activeCourses = courseDAO.getActiveCoursesCount();
        int totalStudents = userDAO.getTotalStudentsCount();
        int totalEnrollments = enrollmentDAO.getTotalEnrollmentsCount();
        int completedEnrollments = enrollmentDAO.getCompletedEnrollmentsCount();
        int averageProgress = enrollmentDAO.getAverageProgressOverall();

        ValidationUtil.getOrCreateCsrfToken(session);

        request.setAttribute("courses", courses);
        request.setAttribute("students", students);
        request.setAttribute("enrollments", enrollments);
        request.setAttribute("categoryStats", categoryStats);

        request.setAttribute("totalCourses", totalCourses);
        request.setAttribute("activeCourses", activeCourses);
        request.setAttribute("totalStudents", totalStudents);
        request.setAttribute("totalEnrollments", totalEnrollments);
        request.setAttribute("completedEnrollments", completedEnrollments);
        request.setAttribute("averageProgress", averageProgress);

        request.getRequestDispatcher("/adminDashboard.jsp").forward(request, response);
    }
}
