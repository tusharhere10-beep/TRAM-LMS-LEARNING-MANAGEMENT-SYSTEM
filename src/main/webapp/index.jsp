<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:if test="${empty featuredCourses and empty totalCourses}">
    <c:redirect url="/home"/>
</c:if>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>TRAM LMS — Online Learning Management System</title>
    <meta name="description" content="Structured online learning platform for browsing courses, enrolling, tracking study progress, and managing curriculum.">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <jsp:include page="/WEB-INF/views/navbar.jsp">
        <jsp:param name="activeNav" value="home"/>
    </jsp:include>

    <main>
        <section class="hero-section">
            <div class="container">
                <c:if test="${needsAdminSetup}">
                    <div class="alert alert-info" role="status">
                        <span>First-time setup: No administrator account exists yet. <a href="${pageContext.request.contextPath}/setup-admin"><strong>Configure your Administrator account</strong></a> to manage courses.</span>
                    </div>
                </c:if>

                <div class="hero-grid">
                    <div class="hero-copy">
                        <p class="hero-kicker">Academic Course &amp; Curriculum Portal</p>
                        <h1 class="hero-title">Structured online learning built for clarity and progress.</h1>
                        <p class="hero-lead">
                            Explore curated computer science courses, enroll in seconds, follow structured syllabus modules, and track completion milestones from a unified student and faculty workspace.
                        </p>
                        <div class="hero-cta-row">
                            <a href="${pageContext.request.contextPath}/courses" class="btn btn-primary btn-lg">Browse Courses</a>
                            <c:choose>
                                <c:when test="${empty sessionScope.user}">
                                    <a href="${pageContext.request.contextPath}/register" class="btn btn-secondary btn-lg">Register as Student</a>
                                </c:when>
                                <c:when test="${sessionScope.user.admin}">
                                    <a href="${pageContext.request.contextPath}/admin/dashboard" class="btn btn-secondary btn-lg">Open Admin Console</a>
                                </c:when>
                                <c:otherwise>
                                    <a href="${pageContext.request.contextPath}/student/dashboard" class="btn btn-secondary btn-lg">Go to My Dashboard</a>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>

                    <div class="hero-visual-panel" aria-label="Platform Workflow Overview">
                        <div>
                            <h2 class="hero-visual-title">Unified Learning Workflow</h2>
                            <p class="hero-visual-sub">Servlet MVC architecture connecting students, courses, and MySQL persistence.</p>
                        </div>
                        <svg class="architecture-diagram-svg" viewBox="0 0 460 230" fill="none" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="LMS workflow: Discover courses, Enroll securely, Track progress">
                            <rect x="8" y="14" width="444" height="58" rx="8" fill="#FFFFFF" stroke="#E2E8F0"/>
                            <rect x="22" y="29" width="28" height="28" rx="6" fill="#EFF6FF"/>
                            <text x="36" y="48" text-anchor="middle" fill="#1D4ED8" font-family="JetBrains Mono, monospace" font-size="12" font-weight="600">01</text>
                            <text x="64" y="40" fill="#0F172A" font-family="Plus Jakarta Sans, sans-serif" font-size="13.5" font-weight="700">Discover &amp; Filter Courses</text>
                            <text x="64" y="57" fill="#64748B" font-family="DM Sans, sans-serif" font-size="11.5">Search by keyword, subject category, or difficulty level</text>

                            <rect x="8" y="86" width="444" height="58" rx="8" fill="#FFFFFF" stroke="#E2E8F0"/>
                            <rect x="22" y="101" width="28" height="28" rx="6" fill="#EFF6FF"/>
                            <text x="36" y="120" text-anchor="middle" fill="#1D4ED8" font-family="JetBrains Mono, monospace" font-size="12" font-weight="600">02</text>
                            <text x="64" y="112" fill="#0F172A" font-family="Plus Jakarta Sans, sans-serif" font-size="13.5" font-weight="700">One-Click Verified Enrollment</text>
                            <text x="64" y="129" fill="#64748B" font-family="DM Sans, sans-serif" font-size="11.5">Duplicate protection enforced at both application and SQL level</text>

                            <rect x="8" y="158" width="444" height="58" rx="8" fill="#FFFFFF" stroke="#E2E8F0"/>
                            <rect x="22" y="173" width="28" height="28" rx="6" fill="#ECFDF5"/>
                            <text x="36" y="192" text-anchor="middle" fill="#047857" font-family="JetBrains Mono, monospace" font-size="12" font-weight="600">03</text>
                            <text x="64" y="184" fill="#0F172A" font-family="Plus Jakarta Sans, sans-serif" font-size="13.5" font-weight="700">Track Syllabus &amp; Completion</text>
                            <text x="64" y="201" fill="#64748B" font-family="DM Sans, sans-serif" font-size="11.5">Access study links and record progress from 0% to 100%</text>
                        </svg>
                    </div>
                </div>

                <div class="kpi-strip" aria-label="Platform Statistics">
                    <div class="kpi-cell">
                        <span class="kpi-value"><c:out value="${totalCourses != null ? totalCourses : 0}"/></span>
                        <span class="kpi-label">Available Courses</span>
                    </div>
                    <div class="kpi-cell">
                        <span class="kpi-value"><c:out value="${totalStudents != null ? totalStudents : 0}"/></span>
                        <span class="kpi-label">Registered Students</span>
                    </div>
                    <div class="kpi-cell">
                        <span class="kpi-value"><c:out value="${totalEnrollments != null ? totalEnrollments : 0}"/></span>
                        <span class="kpi-label">Total Enrollments</span>
                    </div>
                    <div class="kpi-cell">
                        <span class="kpi-value"><c:out value="${categories != null ? categories.size() : 0}"/></span>
                        <span class="kpi-label">Subject Categories</span>
                    </div>
                </div>
            </div>
        </section>

        <section class="page-section">
            <div class="container">
                <div class="section-header">
                    <div>
                        <h2>Featured Courses</h2>
                        <p>Explore active and upcoming curriculum tracks managed by faculty administrators.</p>
                    </div>
                    <a href="${pageContext.request.contextPath}/courses" class="btn btn-secondary">View All Courses</a>
                </div>

                <c:choose>
                    <c:when test="${not empty featuredCourses}">
                        <div class="course-grid">
                            <c:forEach var="course" items="${featuredCourses}">
                                <article class="course-card">
                                    <div class="course-card-band ${course.status == 'UPCOMING' ? 'course-card-band--upcoming' : ''}"></div>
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
                                            <a href="${pageContext.request.contextPath}/course-details?id=${course.id}" class="btn btn-secondary btn-sm">View Details</a>
                                        </div>
                                    </div>
                                </article>
                            </c:forEach>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="empty-state">
                            <h3>No courses published yet</h3>
                            <p>Sign in as an Administrator to add the first set of courses to the catalog.</p>
                            <a href="${pageContext.request.contextPath}/login" class="btn btn-primary">Sign In</a>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </section>

        <section class="page-section page-section--tight">
            <div class="container">
                <div class="section-header">
                    <div>
                        <h2>Built for Students and Administrators</h2>
                        <p>Clean role-based workflows backed by JDBC PreparedStatements and session security.</p>
                    </div>
                </div>
                <div class="feature-grid">
                    <div class="feature-item">
                        <div class="feature-index">01. Student Workspace</div>
                        <h3>Self-Service Enrollment &amp; Progress</h3>
                        <p>Browse courses by topic or difficulty, enroll with instant duplicate checks, and update completion percentages as you finish modules.</p>
                    </div>
                    <div class="feature-item">
                        <div class="feature-index">02. Admin Control</div>
                        <h3>Full Course &amp; Syllabus CRUD</h3>
                        <p>Create, edit, and archive courses, attach curated syllabus links, and monitor live student rosters and enrollment records.</p>
                    </div>
                    <div class="feature-item">
                        <div class="feature-index">03. Security Architecture</div>
                        <h3>PBKDF2 Hashing &amp; Role Guards</h3>
                        <p>Salted password hashing, CSRF token verification, parameterized SQL queries, and dedicated access filters protect every account.</p>
                    </div>
                </div>
            </div>
        </section>
    </main>

    <jsp:include page="/WEB-INF/views/footer.jsp"/>
</body>
</html>
