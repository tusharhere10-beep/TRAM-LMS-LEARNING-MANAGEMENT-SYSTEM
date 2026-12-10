package filter;

import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.User;
import util.ValidationUtil;

/**
 * Global security and role-based access control (RBAC) filter.
 * Responsibilities:
 *  1. Enforces UTF-8 character encoding.
 *  2. Attaches baseline security HTTP headers.
 *  3. Initializes a per-session CSRF token for forms.
 *  4. Protects Admin-only and Student-only routes against unauthorized access.
 *  5. Prevents browser caching of authenticated pages after logout.
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // No startup resources required
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        // Security headers
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");

        String contextPath = request.getContextPath();
        String uri = request.getRequestURI();
        String path = uri.substring(contextPath.length());

        // Allow static assets without session overhead
        if (path.startsWith("/css/") || path.startsWith("/js/") || path.startsWith("/assets/")) {
            chain.doFilter(request, response);
            return;
        }

        // Ensure CSRF token exists for any active or new form session
        HttpSession existingSession = request.getSession(false);
        if (existingSession != null) {
            ValidationUtil.getOrCreateCsrfToken(existingSession);
        }

        boolean isAdminRoute = path.startsWith("/admin")
                || path.equals("/adminDashboard.jsp")
                || path.equals("/courseForm.jsp");

        boolean isStudentRoute = path.startsWith("/student")
                || path.equals("/studentDashboard.jsp")
                || path.equals("/myCourses.jsp")
                || path.equals("/enroll")
                || path.equals("/my-courses")
                || path.equals("/update-progress");

        if (isAdminRoute || isStudentRoute) {
            // Prevent browser back-button cache exposure for protected views
            response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
            response.setHeader("Pragma", "no-cache");
            response.setDateHeader("Expires", 0);

            User user = (existingSession != null) ? (User) existingSession.getAttribute("user") : null;
            if (user == null) {
                response.sendRedirect(contextPath + "/login?message=Please+sign+in+to+continue.");
                return;
            }

            if (isAdminRoute && !user.isAdmin()) {
                request.setAttribute("errorCode", 403);
                request.setAttribute("errorTitle", "Access Denied");
                request.setAttribute("errorMessage", "Administrator privileges are required to view this page.");
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                request.getRequestDispatcher("/error.jsp").forward(request, response);
                return;
            }

            if (isStudentRoute && !user.isStudent()) {
                request.setAttribute("errorCode", 403);
                request.setAttribute("errorTitle", "Student Access Only");
                request.setAttribute("errorMessage", "This section is restricted to Student accounts. Please use the Admin Dashboard.");
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                request.getRequestDispatcher("/error.jsp").forward(request, response);
                return;
            }

            // Route direct JSP hits through their MVC Servlet controllers
            if (path.equals("/adminDashboard.jsp")) {
                response.sendRedirect(contextPath + "/admin/dashboard");
                return;
            }
            if (path.equals("/studentDashboard.jsp")) {
                response.sendRedirect(contextPath + "/student/dashboard");
                return;
            }
            if (path.equals("/myCourses.jsp")) {
                response.sendRedirect(contextPath + "/my-courses");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // No cleanup resources required
    }
}
