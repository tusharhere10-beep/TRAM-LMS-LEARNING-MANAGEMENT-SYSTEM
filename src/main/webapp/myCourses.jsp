<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Enrolled Courses — TRAM LMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <jsp:include page="/WEB-INF/views/navbar.jsp">
        <jsp:param name="activeNav" value="myCourses"/>
    </jsp:include>

    <main>
        <section class="page-banner">
            <div class="container page-banner-row">
                <div>
                    <h1>My Enrolled Courses</h1>
                    <p>View enrollment status, review dates, and update your progress across courses.</p>
                </div>
                <a href="${pageContext.request.contextPath}/courses" class="btn btn-primary">Browse More Courses</a>
            </div>
        </section>

        <section class="page-section page-section--tight">
            <div class="container">
                <c:if test="${not empty param.success}">
                    <div class="alert alert-success" role="status"><c:out value="${param.success}"/></div>
                </c:if>
                <c:if test="${not empty param.error}">
                    <div class="alert alert-error" role="alert"><c:out value="${param.error}"/></div>
                </c:if>

                <c:choose>
                    <c:when test="${not empty enrollments}">
                        <div class="table-shell">
                            <table class="data-table">
                                <thead>
                                    <tr>
                                        <th>Course</th>
                                        <th>Category</th>
                                        <th>Instructor</th>
                                        <th>Enrolled Date</th>
                                        <th>Status</th>
                                        <th>Progress</th>
                                        <th>Update</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="e" items="${enrollments}">
                                        <tr>
                                            <td>
                                                <strong>
                                                    <a href="${pageContext.request.contextPath}/course-details?id=${e.courseId}">
                                                        <c:out value="${e.courseName}"/>
                                                    </a>
                                                </strong>
                                            </td>
                                            <td><c:out value="${e.category}"/></td>
                                            <td><c:out value="${e.instructor}"/></td>
                                            <td class="tabular-nums">
                                                <fmt:formatDate value="${e.enrollmentDate}" pattern="dd MMM yyyy"/>
                                            </td>
                                            <td>
                                                <span class="status-text ${e.progress >= 100 ? 'status-text--completed' : (e.progress > 0 ? 'status-text--progress' : 'status-text--muted')}">
                                                    <c:out value="${e.statusLabel}"/>
                                                </span>
                                            </td>
                                            <td style="min-width: 140px;">
                                                <div class="progress-row" style="margin-bottom: 4px;">
                                                    <span class="tabular-nums"><c:out value="${e.progress}"/>%</span>
                                                </div>
                                                <div class="progress-track">
                                                    <div class="progress-fill ${e.progress >= 100 ? 'progress-fill--complete' : ''}" style="width: ${e.progress}%;"></div>
                                                </div>
                                            </td>
                                            <td>
                                                <form action="${pageContext.request.contextPath}/update-progress" method="post" style="display: flex; gap: 6px; align-items: center;">
                                                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                                                    <input type="hidden" name="courseId" value="${e.courseId}"/>
                                                    <input type="hidden" name="returnTo" value="list"/>
                                                    <select name="progress" aria-label="Progress for <c:out value='${e.courseName}'/>" class="form-select" style="min-height: 36px; padding: 6px 10px; width: 92px;">
                                                        <option value="0" ${e.progress == 0 ? 'selected' : ''}>0%</option>
                                                        <option value="25" ${e.progress == 25 ? 'selected' : ''}>25%</option>
                                                        <option value="50" ${e.progress == 50 ? 'selected' : ''}>50%</option>
                                                        <option value="75" ${e.progress == 75 ? 'selected' : ''}>75%</option>
                                                        <option value="100" ${e.progress == 100 ? 'selected' : ''}>100%</option>
                                                    </select>
                                                    <button type="submit" class="btn btn-secondary btn-sm">Save</button>
                                                </form>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="empty-state">
                            <h3>No enrolled courses yet</h3>
                            <p>Once you enroll in courses from the catalog, they will appear here along with progress controls.</p>
                            <a href="${pageContext.request.contextPath}/courses" class="btn btn-primary">Explore Courses</a>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </section>
    </main>

    <jsp:include page="/WEB-INF/views/footer.jsp"/>
</body>
</html>
