<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${course.courseName}"/> — TRAM LMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <jsp:include page="/WEB-INF/views/navbar.jsp">
        <jsp:param name="activeNav" value="courses"/>
    </jsp:include>

    <main>
        <section class="page-banner">
            <div class="container">
                <div class="meta-line" style="margin-bottom: 10px;">
                    <a href="${pageContext.request.contextPath}/courses">Courses</a>
                    <span class="meta-sep" aria-hidden="true">/</span>
                    <span><c:out value="${course.category}"/></span>
                    <span class="meta-sep" aria-hidden="true">&middot;</span>
                    <span><c:out value="${course.level}"/></span>
                    <span class="meta-sep" aria-hidden="true">&middot;</span>
                    <span><c:out value="${course.duration}"/></span>
                </div>
                <h1><c:out value="${course.courseName}"/></h1>
                <p>Instructor: <strong><c:out value="${course.instructor}"/></strong> &middot; <span class="tabular-nums"><c:out value="${course.enrolledCount}"/></span> students enrolled</p>
            </div>
        </section>

        <section class="page-section page-section--tight">
            <div class="container">
                <c:if test="${not empty param.success}">
                    <div class="alert alert-success" role="status"><c:out value="${param.success}"/></div>
                </c:if>
                <c:if test="${not empty param.info}">
                    <div class="alert alert-info" role="status"><c:out value="${param.info}"/></div>
                </c:if>
                <c:if test="${not empty param.error}">
                    <div class="alert alert-error" role="alert"><c:out value="${param.error}"/></div>
                </c:if>

                <div class="detail-grid">
                    <div>
                        <div class="surface-panel" style="margin-bottom: 24px;">
                            <h2 style="font-size: 1.25rem; margin-bottom: 12px;">Course Overview</h2>
                            <p style="margin-bottom: 0; white-space: pre-line;"><c:out value="${course.description}"/></p>
                        </div>

                        <div class="surface-panel">
                            <div style="display: flex; align-items: center; justify-content: space-between; margin-bottom: 12px;">
                                <h2 style="font-size: 1.25rem; margin-bottom: 0;">Course Syllabus &amp; Modules</h2>
                                <span class="tabular-nums" style="font-size: 0.85rem; color: var(--ink-muted);">
                                    <c:out value="${syllabus != null ? syllabus.size() : 0}"/> modules
                                </span>
                            </div>

                            <c:choose>
                                <c:when test="${not empty syllabus}">
                                    <ul class="syllabus-list">
                                        <c:forEach var="item" items="${syllabus}" varStatus="loop">
                                            <li class="syllabus-item">
                                                <div>
                                                    <div class="syllabus-order">Module <c:out value="${item.moduleOrder}"/></div>
                                                    <div class="syllabus-topic"><c:out value="${item.topic}"/></div>
                                                    <p class="syllabus-desc"><c:out value="${item.description}"/></p>
                                                </div>
                                                <c:if test="${not empty enrollment or (not empty sessionScope.user and sessionScope.user.admin)}">
                                                    <a href="<c:out value='${item.resourceLink}'/>" target="_blank" rel="noopener noreferrer" class="btn btn-secondary btn-sm">
                                                        Open Resource
                                                    </a>
                                                </c:if>
                                            </li>
                                        </c:forEach>
                                    </ul>
                                    <c:if test="${empty enrollment and (empty sessionScope.user or sessionScope.user.student)}">
                                        <p style="margin-top: 16px; margin-bottom: 0; font-size: 0.85rem; color: var(--ink-muted);">
                                            Enroll in this course to unlock direct study resource links and progress tracking.
                                        </p>
                                    </c:if>
                                </c:when>
                                <c:otherwise>
                                    <p style="margin-bottom: 0;">Syllabus topics for this course will be published shortly by the instructor.</p>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>

                    <aside class="surface-panel">
                        <h2 style="font-size: 1.15rem; margin-bottom: 16px;">Enrollment &amp; Status</h2>

                        <div style="display: grid; gap: 12px; margin-bottom: 20px; font-size: 0.9rem;">
                            <div style="display: flex; justify-content: space-between; border-bottom: 1px solid var(--border); padding-bottom: 10px;">
                                <span style="color: var(--ink-muted);">Course Status</span>
                                <span class="status-text ${course.status == 'ACTIVE' ? 'status-text--active' : 'status-text--upcoming'}">
                                    <c:out value="${course.status}"/>
                                </span>
                            </div>
                            <div style="display: flex; justify-content: space-between; border-bottom: 1px solid var(--border); padding-bottom: 10px;">
                                <span style="color: var(--ink-muted);">Duration</span>
                                <strong><c:out value="${course.duration}"/></strong>
                            </div>
                            <div style="display: flex; justify-content: space-between; border-bottom: 1px solid var(--border); padding-bottom: 10px;">
                                <span style="color: var(--ink-muted);">Level</span>
                                <strong><c:out value="${course.level}"/></strong>
                            </div>
                            <div style="display: flex; justify-content: space-between;">
                                <span style="color: var(--ink-muted);">Category</span>
                                <strong><c:out value="${course.category}"/></strong>
                            </div>
                        </div>

                        <c:choose>
                            <c:when test="${not empty sessionScope.user and sessionScope.user.admin}">
                                <a href="${pageContext.request.contextPath}/admin/course/edit?id=${course.id}" class="btn btn-primary btn-block">
                                    Edit Course &amp; Syllabus
                                </a>
                            </c:when>

                            <c:when test="${not empty enrollment}">
                                <div style="padding-top: 16px; border-top: 1px solid var(--border);">
                                    <div class="progress-row">
                                        <span class="status-text ${enrollment.progress >= 100 ? 'status-text--completed' : 'status-text--progress'}">
                                            Status: <c:out value="${enrollment.statusLabel}"/>
                                        </span>
                                        <strong class="tabular-nums"><c:out value="${enrollment.progress}"/>%</strong>
                                    </div>
                                    <div class="progress-track" role="progressbar" aria-valuenow="${enrollment.progress}" aria-valuemin="0" aria-valuemax="100">
                                        <div class="progress-fill ${enrollment.progress >= 100 ? 'progress-fill--complete' : ''}" style="width: ${enrollment.progress}%;"></div>
                                    </div>
                                    <p style="font-size: 0.8rem; color: var(--ink-muted); margin-top: 8px; margin-bottom: 16px;">
                                        Enrolled on <fmt:formatDate value="${enrollment.enrollmentDate}" pattern="dd MMM yyyy"/>
                                    </p>

                                    <form action="${pageContext.request.contextPath}/update-progress" method="post">
                                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                                        <input type="hidden" name="courseId" value="${course.id}"/>
                                        <input type="hidden" name="returnTo" value="details"/>
                                        <label for="progressSelect" class="form-label">Update Learning Progress</label>
                                        <div style="display: flex; gap: 10px;">
                                            <select id="progressSelect" name="progress" class="form-select">
                                                <option value="0" ${enrollment.progress == 0 ? 'selected' : ''}>0% — Not Started</option>
                                                <option value="25" ${enrollment.progress == 25 ? 'selected' : ''}>25% — Module 1 Complete</option>
                                                <option value="50" ${enrollment.progress == 50 ? 'selected' : ''}>50% — Halfway</option>
                                                <option value="75" ${enrollment.progress == 75 ? 'selected' : ''}>75% — Nearly Done</option>
                                                <option value="100" ${enrollment.progress == 100 ? 'selected' : ''}>100% — Completed</option>
                                            </select>
                                            <button type="submit" class="btn btn-primary">Save</button>
                                        </div>
                                    </form>
                                </div>
                            </c:when>

                            <c:when test="${not empty sessionScope.user and sessionScope.user.student}">
                                <c:choose>
                                    <c:when test="${course.enrollable}">
                                        <form action="${pageContext.request.contextPath}/enroll" method="post">
                                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                                            <input type="hidden" name="courseId" value="${course.id}"/>
                                            <button type="submit" class="btn btn-primary btn-lg btn-block">Enroll in This Course</button>
                                        </form>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="alert alert-warning" style="margin-bottom: 0;">
                                            Enrollment is not currently open for this <c:out value="${course.status}"/> course.
                                        </div>
                                    </c:otherwise>
                                </c:choose>
                            </c:when>

                            <c:otherwise>
                                <a href="${pageContext.request.contextPath}/login" class="btn btn-primary btn-lg btn-block">Sign In to Enroll</a>
                                <p style="text-align: center; font-size: 0.85rem; margin-top: 12px; margin-bottom: 0;">
                                    No account yet? <a href="${pageContext.request.contextPath}/register">Register free</a>
                                </p>
                            </c:otherwise>
                        </c:choose>
                    </aside>
                </div>
            </div>
        </section>
    </main>

    <jsp:include page="/WEB-INF/views/footer.jsp"/>
</body>
</html>
