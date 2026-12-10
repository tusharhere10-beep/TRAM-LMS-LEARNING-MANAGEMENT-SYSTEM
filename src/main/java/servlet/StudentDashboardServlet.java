package servlet;

import dao.CourseDAO;
import dao.EnrollmentDAO;
import java.io.IOException;
import java.util.ArrayList;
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
import model.Enrollment;
import model.User;
import util.ValidationUtil;

/**
 * MVC controller for the Student Dashboard.
 * Loads student enrollments, progress metrics, and recommended available courses.
 */
@WebServlet("/student/dashboard")
public class StudentDashboardServlet extends HttpServlet {
    private final EnrollmentDAO enrollmentDAO = new EnrollmentDAO();
    private final CourseDAO courseDAO = new CourseDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null || !user.isStudent()) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        List<Enrollment> enrollments = enrollmentDAO.getEnrollmentsByStudent(user.getId());
        Set<Integer> enrolledIds = new HashSet<>();
        int completedCount = 0;
        int inProgressCount = 0;
        int sumProgress = 0;

        for (Enrollment e : enrollments) {
            enrolledIds.add(e.getCourseId());
            sumProgress += e.getProgress();
            if (e.getProgress() >= 100) {
                completedCount++;
            } else if (e.getProgress() > 0) {
                inProgressCount++;
            }
        }
        int avgProgress = enrollments.isEmpty() ? 0 : Math.round((float) sumProgress / enrollments.size());

        // Build up to 3 recommended active courses not yet enrolled in
        List<Course> recommendedCourses = new ArrayList<>();
        for (Course c : courseDAO.getAllCourses()) {
            if (c.isEnrollable() && !enrolledIds.contains(c.getId())) {
                recommendedCourses.add(c);
                if (recommendedCourses.size() == 3) {
                    break;
                }
            }
        }

        ValidationUtil.getOrCreateCsrfToken(session);
        request.setAttribute("enrollments", enrollments);
        request.setAttribute("recommendedCourses", recommendedCourses);
        request.setAttribute("enrolledCount", enrollments.size());
        request.setAttribute("completedCount", completedCount);
        request.setAttribute("inProgressCount", inProgressCount);
        request.setAttribute("averageProgress", avgProgress);
        request.setAttribute("totalAvailableCourses", courseDAO.getActiveCoursesCount());

        request.getRequestDispatcher("/studentDashboard.jsp").forward(request, response);
    }
}
