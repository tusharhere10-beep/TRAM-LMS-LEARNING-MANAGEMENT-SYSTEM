package servlet;

import dao.UserDAO;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.User;
import util.ValidationUtil;

/**
 * Handles Student and Administrator authentication with session fixation protection and CSRF checks.
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession existing = request.getSession(false);
        if (existing != null && existing.getAttribute("user") != null) {
            User user = (User) existing.getAttribute("user");
            String target = user.isAdmin() ? "/admin/dashboard" : "/student/dashboard";
            response.sendRedirect(request.getContextPath() + target);
            return;
        }

        HttpSession session = request.getSession(true);
        ValidationUtil.getOrCreateCsrfToken(session);
        request.setAttribute("needsAdminSetup", userDAO.getTotalAdminsCount() == 0);
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!ValidationUtil.isValidCsrfToken(request)) {
            request.setAttribute("errorMessage", "Your session expired. Please try signing in again.");
            ValidationUtil.getOrCreateCsrfToken(request.getSession(true));
            request.setAttribute("needsAdminSetup", userDAO.getTotalAdminsCount() == 0);
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        String email = ValidationUtil.trimOrEmpty(request.getParameter("email"));
        String password = request.getParameter("password");

        if (!ValidationUtil.isValidEmail(email) || password == null || password.isEmpty()) {
            request.setAttribute("errorMessage", "Please enter a valid email address and password.");
            request.setAttribute("enteredEmail", email);
            request.setAttribute("needsAdminSetup", userDAO.getTotalAdminsCount() == 0);
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        User user = userDAO.loginUser(email, password);
        if (user != null) {
            // Rotate session ID on authentication to mitigate session fixation
            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession newSession = request.getSession(true);
            newSession.setAttribute("user", user);
            newSession.setAttribute("userId", user.getId());
            newSession.setAttribute("userName", user.getName());
            newSession.setAttribute("userRole", user.getRole());
            newSession.setMaxInactiveInterval(30 * 60);
            ValidationUtil.getOrCreateCsrfToken(newSession);

            String target = user.isAdmin() ? "/admin/dashboard" : "/student/dashboard";
            response.sendRedirect(request.getContextPath() + target);
        } else {
            request.setAttribute("errorMessage", "Invalid email or password. Please check your credentials and try again.");
            request.setAttribute("enteredEmail", email);
            request.setAttribute("needsAdminSetup", userDAO.getTotalAdminsCount() == 0);
            request.getRequestDispatcher("/login.jsp").forward(request, response);
        }
    }
}