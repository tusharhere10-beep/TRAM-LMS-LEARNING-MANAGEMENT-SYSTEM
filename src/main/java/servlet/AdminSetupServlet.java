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
import model.User;
import util.ValidationUtil;

/**
 * One-time Administrator Setup controller.
 * Active ONLY when zero ADMIN accounts exist in the database, allowing fresh local
 * installations to securely create an administrator without hardcoded default credentials.
 * Permanently locks itself once an administrator account is present.
 */
@WebServlet("/setup-admin")
public class AdminSetupServlet extends HttpServlet {
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (userDAO.getTotalAdminsCount() > 0) {
            String msg = URLEncoder.encode("Administrator account is already configured. Please sign in.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/login?message=" + msg);
            return;
        }
        ValidationUtil.getOrCreateCsrfToken(request.getSession(true));
        request.getRequestDispatcher("/setupAdmin.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (userDAO.getTotalAdminsCount() > 0) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        if (!ValidationUtil.isValidCsrfToken(request)) {
            ValidationUtil.getOrCreateCsrfToken(request.getSession(true));
            request.setAttribute("errorMessage", "Session expired. Please submit the setup form again.");
            request.getRequestDispatcher("/setupAdmin.jsp").forward(request, response);
            return;
        }

        String name = ValidationUtil.trimOrEmpty(request.getParameter("name"));
        String email = ValidationUtil.trimOrEmpty(request.getParameter("email"));
        String phone = ValidationUtil.trimOrEmpty(request.getParameter("phone"));
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        request.setAttribute("enteredName", name);
        request.setAttribute("enteredEmail", email);
        request.setAttribute("enteredPhone", phone);

        if (!ValidationUtil.isValidName(name)) {
            request.setAttribute("errorMessage", "Please enter a valid administrator name.");
            request.getRequestDispatcher("/setupAdmin.jsp").forward(request, response);
            return;
        }
        if (!ValidationUtil.isValidEmail(email)) {
            request.setAttribute("errorMessage", "Please enter a valid email address.");
            request.getRequestDispatcher("/setupAdmin.jsp").forward(request, response);
            return;
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            request.setAttribute("errorMessage", "Please enter a valid phone number.");
            request.getRequestDispatcher("/setupAdmin.jsp").forward(request, response);
            return;
        }
        if (!ValidationUtil.isStrongPassword(password)) {
            request.setAttribute("errorMessage", "Password must be at least 8 characters with letters and numbers.");
            request.getRequestDispatcher("/setupAdmin.jsp").forward(request, response);
            return;
        }
        if (!password.equals(confirmPassword)) {
            request.setAttribute("errorMessage", "Passwords do not match.");
            request.getRequestDispatcher("/setupAdmin.jsp").forward(request, response);
            return;
        }
        if (userDAO.isEmailRegistered(email)) {
            request.setAttribute("errorMessage", "This email is already registered.");
            request.getRequestDispatcher("/setupAdmin.jsp").forward(request, response);
            return;
        }

        User admin = new User(name, email.toLowerCase(), password, phone, "ADMIN");
        if (userDAO.registerUser(admin)) {
            String msg = URLEncoder.encode("Administrator account created! Please sign in.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/login?success=" + msg);
        } else {
            request.setAttribute("errorMessage", "Could not create administrator account. Check database connectivity.");
            request.getRequestDispatcher("/setupAdmin.jsp").forward(request, response);
        }
    }
}
