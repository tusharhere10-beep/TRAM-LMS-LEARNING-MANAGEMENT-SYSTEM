<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Sign In — TRAM LMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <jsp:include page="/WEB-INF/views/navbar.jsp">
        <jsp:param name="activeNav" value="login"/>
    </jsp:include>

    <main class="container auth-shell">
        <div class="auth-card">
            <div class="auth-header">
                <h1>Sign in to TRAM LMS</h1>
                <p>Access your student learning dashboard or administrator console.</p>
            </div>

            <c:if test="${not empty param.success}">
                <div class="alert alert-success" role="status"><c:out value="${param.success}"/></div>
            </c:if>
            <c:if test="${not empty requestScope.successMessage}">
                <div class="alert alert-success" role="status"><c:out value="${requestScope.successMessage}"/></div>
            </c:if>
            <c:if test="${not empty param.message}">
                <div class="alert alert-info" role="status"><c:out value="${param.message}"/></div>
            </c:if>
            <c:if test="${not empty requestScope.errorMessage}">
                <div class="alert alert-error" role="alert"><c:out value="${requestScope.errorMessage}"/></div>
            </c:if>

            <form action="${pageContext.request.contextPath}/login" method="post" data-validate="login" novalidate>
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>

                <div class="form-group">
                    <label for="email" class="form-label">Email Address</label>
                    <input type="email" id="email" name="email" class="form-control"
                           value="<c:out value='${enteredEmail}'/>"
                           placeholder="student@college.edu" autocomplete="email" required>
                    <span id="emailError" class="field-error"></span>
                </div>

                <div class="form-group">
                    <label for="password" class="form-label">Password</label>
                    <input type="password" id="password" name="password" class="form-control"
                           placeholder="Enter your password" autocomplete="current-password" required>
                    <span id="passwordError" class="field-error"></span>
                </div>

                <button type="submit" class="btn btn-primary btn-lg btn-block">Sign In</button>
            </form>

            <div class="auth-footer">
                <p style="margin-bottom: 8px;">New student? <a href="${pageContext.request.contextPath}/register">Create a Student Account</a></p>
                <c:if test="${needsAdminSetup}">
                    <p style="margin-bottom: 0; font-size: 0.85rem;">
                        Setting up for the first time? <a href="${pageContext.request.contextPath}/setup-admin">Create Administrator Account</a>
                    </p>
                </c:if>
            </div>
        </div>
    </main>

    <jsp:include page="/WEB-INF/views/footer.jsp"/>
</body>
</html>
