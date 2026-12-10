<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Student Dashboard — TRAM LMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <jsp:include page="/WEB-INF/views/navbar.jsp">
        <jsp:param name="activeNav" value="dashboard"/>
    </jsp:include>

    <main>
        <section class="page-banner">
            <div class="container page-banner-row">
                <div>
                    <h1>Welcome back, <c:out value="${sessionScope.user.name}"/></h1>
                    <p>Track your active enrollments, resume syllabus modules, and discover new courses.</p>
                </div>
                <a href="${pageContext.request.contextPath}/courses" class="btn btn-primary">Explore Catalog</a>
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

                <div class="stats-grid">
                    <div class="stat-card">
                        <div class="stat-label">Enrolled Courses</div>
                        <div class="stat-number"><c:out value="${enrolledCount != null ? enrolledCount : 0}"/></div>
                        <div class="stat-sub">Active learning tracks</div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-label">In Progress</div>
                        <div class="stat-number"><c:out value="${inProgressCount != null ? inProgressCount : 0}"/></div>
                        <div class="stat-sub">Currently underway</div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-label">Completed</div>
                        <div class="stat-number"><c:out value="${completedCount != null ? completedCount : 0}"/></div>
                        <div class="stat-sub">Reached 100% progress</div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-label">Average Progress</div>
                        <div class="stat-number"><c:out value="${averageProgress != null ? averageProgress : 0}"/>%</div>
                        <div class="stat-sub">Across enrolled courses</div>
                    </div>
                </div>

                <div class="section-header">
                    <div>
                        <h2>My Enrolled Courses</h2>
                        <p>Continue learning or update your course completion milestone.</p>
                    </div>
                    <a href="${pageContext.request.contextPath}/my-courses" class="btn btn-secondary btn-sm">Manage All Enrollments</a>
                </div>

                <c:choose>
                    <c:when test="${not empty enrollments}">
                        <div class="course-grid">
                            <c:forEach var="e" items="${enrollments}">
                                <article class="course-card">
                                    <div class="course-card-band"></div>
                                    <div class="course-card-body">
                                        <div class="meta-line">
                                            <span><c:out value="${e.category}"/></span>
                                            <span class="meta-sep" aria-hidden="true">&middot;</span>
                                            <span><c:out value="${e.courseLevel}"/></span>
                                            <span class="meta-sep" aria-hidden="true">&middot;</span>
                                            <span class="status-text ${e.progress >= 100 ? 'status-text--completed' : (e.progress > 0 ? 'status-text--progress' : 'status-text--muted')}">
                                                <c:out value="${e.statusLabel}"/>
                                            </span>
                                        </div>

                                        <h3 class="course-card-title">
                                            <a href="${pageContext.request.contextPath}/course-details?id=${e.courseId}">
                                                <c:out value="${e.courseName}"/>
                                            </a>
                                        </h3>

                                        <p style="font-size: 0.85rem; margin-bottom: 14px;">
                                            Instructor: <c:out value="${e.instructor}"/>
                                        </p>

                                        <div class="progress-row">
                                            <span>Progress</span>
                                            <strong class="tabular-nums"><c:out value="${e.progress}"/>%</strong>
                                        </div>
                                        <div class="progress-track" style="margin-bottom: 18px;" role="progressbar" aria-valuenow="${e.progress}" aria-valuemin="0" aria-valuemax="100">
                                            <div class="progress-fill ${e.progress >= 100 ? 'progress-fill--complete' : ''}" style="width: ${e.progress}%;"></div>
                                        </div>

                                        <div class="course-card-footer">
                                            <span class="instructor-label">
                                                Enrolled <fmt:formatDate value="${e.enrollmentDate}" pattern="dd MMM yyyy"/>
                                            </span>
                                            <a href="${pageContext.request.contextPath}/course-details?id=${e.courseId}" class="btn btn-primary btn-sm">Continue</a>
                                        </div>
                                    </div>
                                </article>
                            </c:forEach>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="empty-state">
                            <h3>You have not enrolled in any courses yet</h3>
                            <p>Browse the course catalog to discover computer science, web development, and database courses.</p>
                            <a href="${pageContext.request.contextPath}/courses" class="btn btn-primary">Browse Available Courses</a>
                        </div>
                    </c:otherwise>
                </c:choose>

                <c:if test="${not empty recommendedCourses}">
                    <hr class="divider">
                    <div class="section-header">
                        <div>
                            <h2>Recommended Courses</h2>
                            <p>Open courses available for immediate enrollment.</p>
                        </div>
                        <a href="${pageContext.request.contextPath}/courses" class="btn btn-secondary btn-sm">Full Catalog</a>
                    </div>

                    <div class="course-grid">
                        <c:forEach var="course" items="${recommendedCourses}">
                            <article class="course-card">
                                <div class="course-card-band"></div>
                                <div class="course-card-body">
                                    <div class="meta-line">
                                        <span><c:out value="${course.category}"/></span>
                                        <span class="meta-sep" aria-hidden="true">&middot;</span>
                                        <span><c:out value="${course.level}"/></span>
                                        <span class="meta-sep" aria-hidden="true">&middot;</span>
                                        <span><c:out value="${course.duration}"/></span>
                                    </div>
                                    <h3 class="course-card-title">
                                        <a href="${pageContext.request.contextPath}/course-details?id=${course.id}">
                                            <c:out value="${course.courseName}"/>
                                        </a>
                                    </h3>
                                    <p class="course-card-desc"><c:out value="${course.description}"/></p>
                                    <div class="course-card-footer">
                                        <span class="instructor-label"><c:out value="${course.instructor}"/></span>
                                        <a href="${pageContext.request.contextPath}/course-details?id=${course.id}" class="btn btn-secondary btn-sm">View Course</a>
                                    </div>
                                </div>
                            </article>
                        </c:forEach>
                    </div>
                </c:if>
            </div>
        </section>
    </main>

    <jsp:include page="/WEB-INF/views/footer.jsp"/>
</body>
</html>