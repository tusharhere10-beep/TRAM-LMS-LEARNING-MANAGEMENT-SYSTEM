<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>First-Time Administrator Setup — TRAM LMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <jsp:include page="/WEB-INF/views/navbar.jsp">
        <jsp:param name="activeNav" value="login"/>
    </jsp:include>

    <main class="container auth-shell">
        <div class="auth-card">
            <div class="auth-header">
                <h1>Administrator Setup</h1>
                <p>Create the initial system administrator account. This setup page automatically locks once an admin account exists.</p>
            </div>

            <c:if test="${not empty requestScope.errorMessage}">
                <div class="alert alert-error" role="alert"><c:out value="${requestScope.errorMessage}"/></div>
            </c:if>

            <form action="${pageContext.request.contextPath}/setup-admin" method="post" data-validate="register" novalidate>
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>

                <div class="form-group">
                    <label for="name" class="form-label">Administrator Full Name</label>
                    <input type="text" id="name" name="name" class="form-control"
                           value="<c:out value='${enteredName}'/>"
                           placeholder="Dr. Faculty Administrator" required>
                    <span id="nameError" class="field-error"></span>
                </div>

                <div class="form-group">
                    <label for="email" class="form-label">Administrator Email</label>
                    <input type="email" id="email" name="email" class="form-control"
                           value="<c:out value='${enteredEmail}'/>"
                           placeholder="admin@college.edu" required>
                    <span id="emailError" class="field-error"></span>
                </div>

                <div class="form-group">
                    <label for="phone" class="form-label">Contact Number</label>
                    <input type="tel" id="phone" name="phone" class="form-control"
                           value="<c:out value='${enteredPhone}'/>"
                           placeholder="+91 98765 00000" required>
                    <span id="phoneError" class="field-error"></span>
                </div>

                <div class="form-group">
                    <label for="password" class="form-label">Admin Password</label>
                    <input type="password" id="password" name="password" class="form-control"
                           placeholder="Strong password (8+ chars, letters & numbers)" required>
                    <span id="passwordError" class="field-error"></span>
                </div>

                <div class="form-group">
                    <label for="confirmPassword" class="form-label">Confirm Password</label>
                    <input type="password" id="confirmPassword" name="confirmPassword" class="form-control"
                           placeholder="Re-enter admin password" required>
                    <span id="confirmPasswordError" class="field-error"></span>
                </div>

                <button type="submit" class="btn btn-primary btn-lg btn-block">Create Administrator Account</button>
            </form>

            <div class="auth-footer">
                <a href="${pageContext.request.contextPath}/login">Return to Sign In</a>
            </div>
        </div>
    </main>

    <jsp:include page="/WEB-INF/views/footer.jsp"/>
</body>
</html>
