<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Student Registration — TRAM LMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <jsp:include page="/WEB-INF/views/navbar.jsp">
        <jsp:param name="activeNav" value="register"/>
    </jsp:include>

    <main class="container auth-shell">
        <div class="auth-card">
            <div class="auth-header">
                <h1>Create Student Account</h1>
                <p>Register to enroll in courses, access syllabus materials, and track progress.</p>
            </div>

            <c:if test="${not empty requestScope.errorMessage}">
                <div class="alert alert-error" role="alert"><c:out value="${requestScope.errorMessage}"/></div>
            </c:if>

            <form action="${pageContext.request.contextPath}/register" method="post" data-validate="register" novalidate>
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>

                <div class="form-group">
                    <label for="name" class="form-label">Full Name</label>
                    <input type="text" id="name" name="name" class="form-control"
                           value="<c:out value='${enteredName}'/>"
                           placeholder="Aarav Sharma" autocomplete="name" required>
                    <span id="nameError" class="field-error"></span>
                </div>

                <div class="form-group">
                    <label for="email" class="form-label">Email Address</label>
                    <input type="email" id="email" name="email" class="form-control"
                           value="<c:out value='${enteredEmail}'/>"
                           placeholder="aarav.sharma@college.edu" autocomplete="email" required>
                    <span id="emailError" class="field-error"></span>
                </div>

                <div class="form-group">
                    <label for="phone" class="form-label">Phone Number</label>
                    <input type="tel" id="phone" name="phone" class="form-control"
                           value="<c:out value='${enteredPhone}'/>"
                           placeholder="+91 98765 43210" autocomplete="tel" required>
                    <span id="phoneError" class="field-error"></span>
                </div>

                <div class="form-group">
                    <label for="password" class="form-label">Password</label>
                    <input type="password" id="password" name="password" class="form-control"
                           placeholder="Minimum 8 characters" autocomplete="new-password" required>
                    <span class="form-hint">Must be at least 8 characters and include both letters and numbers.</span>
                    <span id="passwordError" class="field-error"></span>
                </div>

                <div class="form-group">
                    <label for="confirmPassword" class="form-label">Confirm Password</label>
                    <input type="password" id="confirmPassword" name="confirmPassword" class="form-control"
                           placeholder="Re-enter your password" autocomplete="new-password" required>
                    <span id="confirmPasswordError" class="field-error"></span>
                </div>

                <button type="submit" class="btn btn-primary btn-lg btn-block">Create Student Account</button>
            </form>

            <div class="auth-footer">
                Already have an account? <a href="${pageContext.request.contextPath}/login">Sign In</a>
            </div>
        </div>
    </main>

    <jsp:include page="/WEB-INF/views/footer.jsp"/>
</body>
</html>
