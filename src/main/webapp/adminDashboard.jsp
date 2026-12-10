<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Console — TRAM LMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <jsp:include page="/WEB-INF/views/navbar.jsp">
        <jsp:param name="activeNav" value="admin"/>
    </jsp:include>

    <main>
        <section class="page-banner">
            <div class="container page-banner-row">
                <div>
                    <h1>Administrator Console</h1>
                    <p>Manage courses, syllabus modules, registered students, and platform enrollments.</p>
                </div>
                <a href="${pageContext.request.contextPath}/admin/course/add" class="btn btn-primary">Add New Course</a>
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
                        <div class="stat-label">Registered Students</div>
                        <div class="stat-number"><c:out value="${totalStudents != null ? totalStudents : 0}"/></div>
                        <div class="stat-sub">Active learner accounts</div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-label">Total Courses</div>
                        <div class="stat-number"><c:out value="${totalCourses != null ? totalCourses : 0}"/></div>
                        <div class="stat-sub"><c:out value="${activeCourses != null ? activeCourses : 0}"/> open for enrollment</div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-label">Total Enrollments</div>
                        <div class="stat-number"><c:out value="${totalEnrollments != null ? totalEnrollments : 0}"/></div>
                        <div class="stat-sub"><c:out value="${completedEnrollments != null ? completedEnrollments : 0}"/> completed</div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-label">Avg. Completion</div>
                        <div class="stat-number"><c:out value="${averageProgress != null ? averageProgress : 0}"/>%</div>
                        <div class="stat-sub">Platform-wide progress</div>
                    </div>
                </div>

                <c:if test="${not empty categoryStats}">
                    <div class="category-bars">
                        <h3>Course Distribution by Category</h3>
                        <div class="bar-grid">
                            <c:forEach var="entry" items="${categoryStats}">
                                <c:set var="pct" value="${totalCourses > 0 ? (entry.value * 100) / totalCourses : 0}"/>
                                <div>
                                    <div class="bar-item-head">
                                        <span><c:out value="${entry.key}"/></span>
                                        <strong class="tabular-nums"><c:out value="${entry.value}"/></strong>
                                    </div>
                                    <div class="progress-track">
                                        <div class="progress-fill" style="width: ${pct}%;"></div>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </div>
                </c:if>

                <div class="tab-bar" role="tablist" aria-label="Admin Management Sections">
                    <button type="button" class="tab-btn active" role="tab" aria-selected="true" data-tab-target="panel-courses">
                        Courses (<c:out value="${courses != null ? courses.size() : 0}"/>)
                    </button>
                    <button type="button" class="tab-btn" role="tab" aria-selected="false" data-tab-target="panel-students">
                        Registered Students (<c:out value="${students != null ? students.size() : 0}"/>)
                    </button>
                    <button type="button" class="tab-btn" role="tab" aria-selected="false" data-tab-target="panel-enrollments">
                        Enrollments (<c:out value="${enrollments != null ? enrollments.size() : 0}"/>)
                    </button>
                </div>

                <!-- Tab 1: Courses Management -->
                <div id="panel-courses" class="tab-panel active" role="tabpanel">
                    <c:choose>
                        <c:when test="${not empty courses}">
                            <div class="table-shell">
                                <table class="data-table">
                                    <thead>
                                        <tr>
                                            <th>ID</th>
                                            <th>Course Title</th>
                                            <th>Category</th>
                                            <th>Instructor</th>
                                            <th>Duration</th>
                                            <th>Level</th>
                                            <th>Status</th>
                                            <th class="num-col">Enrolled</th>
                                            <th>Actions</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="course" items="${courses}">
                                            <tr>
                                                <td class="tabular-nums">#<c:out value="${course.id}"/></td>
                                                <td>
                                                    <strong>
                                                        <a href="${pageContext.request.contextPath}/course-details?id=${course.id}">
                                                            <c:out value="${course.courseName}"/>
                                                        </a>
                                                    </strong>
                                                </td>
                                                <td><c:out value="${course.category}"/></td>
                                                <td><c:out value="${course.instructor}"/></td>
                                                <td><c:out value="${course.duration}"/></td>
                                                <td><c:out value="${course.level}"/></td>
                                                <td>
                                                    <span class="status-text ${course.status == 'ACTIVE' ? 'status-text--active' : (course.status == 'UPCOMING' ? 'status-text--upcoming' : 'status-text--muted')}">
                                                        <c:out value="${course.status}"/>
                                                    </span>
                                                </td>
                                                <td class="num-col"><c:out value="${course.enrolledCount}"/></td>
                                                <td>
                                                    <div class="table-actions">
                                                        <a href="${pageContext.request.contextPath}/admin/course/edit?id=${course.id}" class="btn btn-secondary btn-sm">Edit</a>
                                                        <button type="button" class="btn btn-danger btn-sm" data-confirm-trigger="del-course-${course.id}">Delete</button>
                                                        <span id="del-course-${course.id}" style="display: none; gap: 6px; align-items: center;">
                                                            <form action="${pageContext.request.contextPath}/admin/course/delete" method="post" class="inline-form">
                                                                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                                                                <input type="hidden" name="id" value="${course.id}"/>
                                                                <button type="submit" class="btn btn-danger btn-sm">Confirm</button>
                                                            </form>
                                                            <button type="button" class="btn btn-secondary btn-sm" data-confirm-cancel="del-course-${course.id}">Cancel</button>
                                                        </span>
                                                    </div>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="empty-state">
                                <h3>No courses created yet</h3>
                                <p>Add your first course to make it available to students.</p>
                                <a href="${pageContext.request.contextPath}/admin/course/add" class="btn btn-primary">Add New Course</a>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>

                <!-- Tab 2: Registered Students -->
                <div id="panel-students" class="tab-panel" role="tabpanel">
                    <c:choose>
                        <c:when test="${not empty students}">
                            <div class="table-shell">
                                <table class="data-table">
                                    <thead>
                                        <tr>
                                            <th>ID</th>
                                            <th>Student Name</th>
                                            <th>Email Address</th>
                                            <th>Phone</th>
                                            <th class="num-col">Enrolled Courses</th>
                                            <th class="num-col">Avg. Progress</th>
                                            <th>Joined</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="st" items="${students}">
                                            <tr>
                                                <td class="tabular-nums">#<c:out value="${st.id}"/></td>
                                                <td><strong><c:out value="${st.name}"/></strong></td>
                                                <td><c:out value="${st.email}"/></td>
                                                <td class="tabular-nums"><c:out value="${st.phone}"/></td>
                                                <td class="num-col"><c:out value="${st.enrolledCoursesCount}"/></td>
                                                <td class="num-col"><c:out value="${st.averageProgress}"/>%</td>
                                                <td class="tabular-nums">
                                                    <fmt:formatDate value="${st.createdAt}" pattern="dd MMM yyyy"/>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="empty-state">
                                <h3>No students registered yet</h3>
                                <p>Student accounts created via the registration form will appear in this directory.</p>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>

                <!-- Tab 3: Student Enrollments -->
                <div id="panel-enrollments" class="tab-panel" role="tabpanel">
                    <c:choose>
                        <c:when test="${not empty enrollments}">
                            <div class="table-shell">
                                <table class="data-table">
                                    <thead>
                                        <tr>
                                            <th>ID</th>
                                            <th>Student</th>
                                            <th>Email</th>
                                            <th>Course</th>
                                            <th>Category</th>
                                            <th>Enrolled Date</th>
                                            <th>Status</th>
                                            <th class="num-col">Progress</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="en" items="${enrollments}">
                                            <tr>
                                                <td class="tabular-nums">#<c:out value="${en.id}"/></td>
                                                <td><strong><c:out value="${en.studentName}"/></strong></td>
                                                <td><c:out value="${en.studentEmail}"/></td>
                                                <td><c:out value="${en.courseName}"/></td>
                                                <td><c:out value="${en.category}"/></td>
                                                <td class="tabular-nums">
                                                    <fmt:formatDate value="${en.enrollmentDate}" pattern="dd MMM yyyy"/>
                                                </td>
                                                <td>
                                                    <span class="status-text ${en.progress >= 100 ? 'status-text--completed' : (en.progress > 0 ? 'status-text--progress' : 'status-text--muted')}">
                                                        <c:out value="${en.statusLabel}"/>
                                                    </span>
                                                </td>
                                                <td class="num-col"><c:out value="${en.progress}"/>%</td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="empty-state">
                                <h3>No enrollments recorded yet</h3>
                                <p>When students enroll in courses, live enrollment records and completion metrics appear here.</p>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </section>
    </main>

    <jsp:include page="/WEB-INF/views/footer.jsp"/>
</body>
</html>