<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Notice — TRAM LMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <jsp:include page="/WEB-INF/views/navbar.jsp"/>

    <main class="container auth-shell">
        <div class="auth-card" style="text-align: center;">
            <p class="tabular-nums" style="font-size: 2.25rem; font-weight: 700; color: var(--accent); margin-bottom: 8px;">
                <c:out value="${not empty errorCode ? errorCode : (not empty requestScope['javax.servlet.error.status_code'] ? requestScope['javax.servlet.error.status_code'] : 500)}"/>
            </p>
            <h1 style="font-size: 1.5rem; margin-bottom: 12px;">
                <c:out value="${not empty errorTitle ? errorTitle : 'Something went wrong'}"/>
            </h1>
            <p style="margin-bottom: 24px;">
                <c:out value="${not empty errorMessage ? errorMessage : 'We could not complete your request right now. Please try again or return to the home page.'}"/>
            </p>
            <div style="display: flex; gap: 12px; justify-content: center; flex-wrap: wrap;">
                <a href="${pageContext.request.contextPath}/home" class="btn btn-primary">Return Home</a>
                <a href="${pageContext.request.contextPath}/courses" class="btn btn-secondary">Browse Courses</a>
            </div>
        </div>
    </main>

    <jsp:include page="/WEB-INF/views/footer.jsp"/>
</body>
</html>
