package util;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Set;
import java.util.regex.Pattern;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/**
 * Centralized server-side input validation, sanitization, and CSRF token utilities.
 */
public final class ValidationUtil {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[0-9+\\-()\\s]{7,20}$");
    private static final Pattern NAME_PATTERN =
            Pattern.compile("^[A-Za-z][A-Za-z\\s.'-]{1,99}$");

    private static final Set<String> VALID_LEVELS = Set.of("Beginner", "Intermediate", "Advanced");
    private static final Set<String> VALID_STATUSES = Set.of("ACTIVE", "UPCOMING", "ARCHIVED");

    public static final String CSRF_SESSION_ATTR = "csrfToken";
    public static final String CSRF_PARAM_NAME = "csrfToken";

    private ValidationUtil() {}

    public static String trimOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    public static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static boolean isValidName(String name) {
        return name != null && NAME_PATTERN.matcher(name.trim()).matches();
    }

    public static boolean isValidEmail(String email) {
        return email != null && email.trim().length() <= 120 && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    /**
     * Requires at least 8 characters with both letters and digits.
     */
    public static boolean isStrongPassword(String password) {
        if (password == null || password.length() < 8 || password.length() > 72) {
            return false;
        }
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) hasLetter = true;
            if (Character.isDigit(c)) hasDigit = true;
        }
        return hasLetter && hasDigit;
    }

    public static boolean isValidHttpUrl(String url) {
        if (!isNotBlank(url)) return false;
        String lower = url.trim().toLowerCase();
        return (lower.startsWith("https://") || lower.startsWith("http://")) && url.trim().length() <= 255;
    }

    public static String sanitizeLevel(String level) {
        if (level != null && VALID_LEVELS.contains(level.trim())) {
            return level.trim();
        }
        return "Beginner";
    }

    public static String sanitizeStatus(String status) {
        if (status != null && VALID_STATUSES.contains(status.trim().toUpperCase())) {
            return status.trim().toUpperCase();
        }
        return "ACTIVE";
    }

    /**
     * Safely parses a positive integer parameter, returning -1 if invalid.
     */
    public static int parsePositiveInt(String raw) {
        if (!isNotBlank(raw)) return -1;
        try {
            int val = Integer.parseInt(raw.trim());
            return val > 0 ? val : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * Safely parses a progress percentage in [0, 100], returning -1 if invalid.
     */
    public static int parseProgress(String raw) {
        if (!isNotBlank(raw)) return -1;
        try {
            int val = Integer.parseInt(raw.trim());
            return (val >= 0 && val <= 100) ? val : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * Retrieves or creates a per-session CSRF synchronizer token.
     */
    public static String getOrCreateCsrfToken(HttpSession session) {
        Object existing = session.getAttribute(CSRF_SESSION_ATTR);
        if (existing instanceof String && !((String) existing).isEmpty()) {
            return (String) existing;
        }
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        session.setAttribute(CSRF_SESSION_ATTR, token);
        return token;
    }

    /**
     * Validates the submitted CSRF token against the active session token using constant-time comparison.
     */
    public static boolean isValidCsrfToken(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        Object sessionToken = session.getAttribute(CSRF_SESSION_ATTR);
        String requestToken = request.getParameter(CSRF_PARAM_NAME);
        if (!(sessionToken instanceof String) || requestToken == null) {
            return false;
        }
        return MessageDigest.isEqual(
                ((String) sessionToken).getBytes(StandardCharsets.UTF_8),
                requestToken.getBytes(StandardCharsets.UTF_8)
        );
    }
}
