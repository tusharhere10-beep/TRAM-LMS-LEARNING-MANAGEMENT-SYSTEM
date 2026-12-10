package servlet;

import dao.CourseDAO;
import dao.EnrollmentDAO;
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
import model.Enrollment;
import model.User;
import util.ValidationUtil;

/**
 * Handles student course enrollment, duplicate prevention, enrolled courses listing,
 * and learning progress updates.
 */
@WebServlet({"/enroll", "/my-courses", "/update-progress"})
public class EnrollmentServlet extends HttpServlet {
    private final EnrollmentDAO enrollmentDAO = new EnrollmentDAO();
    private final CourseDAO courseDAO = new CourseDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null || !user.isStudent()) {
            response.sendRedirect(request.getContextPath() + "/login?message=Please+sign+in+as+a+student.");
            return;
        }

        List<Enrollment> enrollments = enrollmentDAO.getEnrollmentsByStudent(user.getId());
        int completedCount = 0;
        int inProgressCount = 0;
        int totalProgress = 0;
        for (Enrollment e : enrollments) {
            totalProgress += e.getProgress();
            if (e.getProgress() >= 100) {
                completedCount++;
            } else if (e.getProgress() > 0) {
                inProgressCount++;
            }
        }
        int avgProgress = enrollments.isEmpty() ? 0 : Math.round((float) totalProgress / enrollments.size());

        request.setAttribute("enrollments", enrollments);
        request.setAttribute("completedCount", completedCount);
        request.setAttribute("inProgressCount", inProgressCount);
        request.setAttribute("averageProgress", avgProgress);
        ValidationUtil.getOrCreateCsrfToken(session);

        request.getRequestDispatcher("/myCourses.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null || !user.isStudent()) {
            response.sendRedirect(request.getContextPath() + "/login?message=Please+sign+in+as+a+student.");
            return;
        }

        if (!ValidationUtil.isValidCsrfToken(request)) {
            String msg = URLEncoder.encode("Invalid or expired session token. Please try again.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/my-courses?error=" + msg);
            return;
        }

        String path = request.getServletPath();
        if ("/update-progress".equals(path)) {
            handleUpdateProgress(request, response, user);
        } else {
            handleEnroll(request, response, user);
        }
    }

    private void handleEnroll(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {
        int courseId = ValidationUtil.parsePositiveInt(request.getParameter("courseId"));
        if (courseId <= 0) {
            String msg = URLEncoder.encode("Invalid course selected.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/courses?error=" + msg);
            return;
        }

        Course course = courseDAO.getCourseById(courseId);
        if (course == null) {
            String msg = URLEncoder.encode("Selected course does not exist.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/courses?error=" + msg);
            return;
        }

        if (!course.isEnrollable()) {
            String msg = URLEncoder.encode("This course is not currently open for enrollment.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/course-details?id=" + courseId + "&error=" + msg);
            return;
        }

        if (enrollmentDAO.isAlreadyEnrolled(user.getId(), courseId)) {
            String msg = URLEncoder.encode("You are already enrolled in this course.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/course-details?id=" + courseId + "&info=" + msg);
            return;
        }

        if (enrollmentDAO.enrollStudent(user.getId(), courseId)) {
            String msg = URLEncoder.encode("Successfully enrolled in " + course.getCourseName() + "!", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/course-details?id=" + courseId + "&success=" + msg);
        } else {
            String msg = URLEncoder.encode("Could not complete enrollment. You may already be enrolled.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/course-details?id=" + courseId + "&error=" + msg);
        }
    }

    private void handleUpdateProgress(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {
        int courseId = ValidationUtil.parsePositiveInt(request.getParameter("courseId"));
        int progress = ValidationUtil.parseProgress(request.getParameter("progress"));
        String returnTo = ValidationUtil.trimOrEmpty(request.getParameter("returnTo"));

        if (courseId <= 0 || progress < 0) {
            String msg = URLEncoder.encode("Invalid progress value. Must be between 0 and 100.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/my-courses?error=" + msg);
            return;
        }

        if (!enrollmentDAO.isAlreadyEnrolled(user.getId(), courseId)) {
            String msg = URLEncoder.encode("You must be enrolled in a course to update its progress.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/courses?error=" + msg);
            return;
        }

        boolean updated = enrollmentDAO.updateProgress(user.getId(), courseId, progress);
        String redirectBase = "details".equals(returnTo)
                ? (request.getContextPath() + "/course-details?id=" + courseId + "&")
                : (request.getContextPath() + "/my-courses?");

        if (updated) {
            String msg = URLEncoder.encode("Learning progress updated to " + progress + "%.", StandardCharsets.UTF_8);
            response.sendRedirect(redirectBase + "success=" + msg);
        } else {
            String msg = URLEncoder.encode("Unable to save progress right now.", StandardCharsets.UTF_8);
            response.sendRedirect(redirectBase + "error=" + msg);
        }
    }
}