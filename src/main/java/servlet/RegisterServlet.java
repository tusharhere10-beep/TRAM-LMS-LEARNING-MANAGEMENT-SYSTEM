package servlet;

import dao.UserDAO;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.User;
import util.ValidationUtil;

/**
 * Handles new Student registration with strict server-side input validation.
 * Always assigns the STUDENT role server-side to prevent privilege escalation.
 */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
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
        ValidationUtil.getOrCreateCsrfToken(request.getSession(true));
        request.getRequestDispatcher("/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!ValidationUtil.isValidCsrfToken(request)) {
            ValidationUtil.getOrCreateCsrfToken(request.getSession(true));
            request.setAttribute("errorMessage", "Your form session expired. Please submit again.");
            request.getRequestDispatcher("/register.jsp").forward(request, response);
            return;
        }

        String name = ValidationUtil.trimOrEmpty(request.getParameter("name"));
        String email = ValidationUtil.trimOrEmpty(request.getParameter("email"));
        String phone = ValidationUtil.trimOrEmpty(request.getParameter("phone"));
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        // Preserve non-sensitive fields if validation fails
        request.setAttribute("enteredName", name);
        request.setAttribute("enteredEmail", email);
        request.setAttribute("enteredPhone", phone);

        String validationError = validateRegistration(name, email, phone, password, confirmPassword);
        if (validationError != null) {
            request.setAttribute("errorMessage", validationError);
            request.getRequestDispatcher("/register.jsp").forward(request, response);
            return;
        }

        if (userDAO.isEmailRegistered(email)) {
            request.setAttribute("errorMessage", "An account with this email already exists. Please sign in instead.");
            request.getRequestDispatcher("/register.jsp").forward(request, response);
            return;
        }

        // Security: Never trust client-supplied role parameters during public registration
        User newStudent = new User(name, email.toLowerCase(), password, phone, "STUDENT");
        if (userDAO.registerUser(newStudent)) {
            String msg = URLEncoder.encode("Account created successfully! Please sign in.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/login?success=" + msg);
        } else {
            request.setAttribute("errorMessage", "Unable to complete registration right now. Please try again shortly.");
            request.getRequestDispatcher("/register.jsp").forward(request, response);
        }
    }

    private String validateRegistration(String name, String email, String phone,
                                        String password, String confirmPassword) {
        if (!ValidationUtil.isValidName(name)) {
            return "Please enter a valid full name (2 to 100 alphabetic characters).";
        }
        if (!ValidationUtil.isValidEmail(email)) {
            return "Please enter a valid email address (for example, name@college.edu).";
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            return "Please enter a valid phone number (7 to 20 digits).";
        }
        if (!ValidationUtil.isStrongPassword(password)) {
            return "Password must be at least 8 characters long and include both letters and numbers.";
        }
        if (confirmPassword == null || !password.equals(confirmPassword)) {
            return "Passwords do not match. Please re-enter your confirmation password.";
        }
        return null;
    }
}