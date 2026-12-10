<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Course Catalog — TRAM LMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <jsp:include page="/WEB-INF/views/navbar.jsp">
        <jsp:param name="activeNav" value="courses"/>
    </jsp:include>

    <main>
        <section class="page-banner">
            <div class="container page-banner-row">
                <div>
                    <h1>Course Catalog</h1>
                    <p>Search by title, instructor, subject category, or difficulty level.</p>
                </div>
                <span id="courseResultsCount" class="tabular-nums" style="color: var(--ink-muted); font-size: 0.9rem;">
                    <c:out value="${courses != null ? courses.size() : 0}"/> courses
                </span>
            </div>
        </section>

        <section class="page-section page-section--tight">
            <div class="container">
                <c:if test="${not empty param.error}">
                    <div class="alert alert-error" role="alert"><c:out value="${param.error}"/></div>
                </c:if>
                <c:if test="${not empty param.success}">
                    <div class="alert alert-success" role="status"><c:out value="${param.success}"/></div>
                </c:if>

                <div class="filter-panel">
                    <form action="${pageContext.request.contextPath}/courses" method="get" class="filter-form">
                        <div>
                            <label for="liveCourseSearch" class="form-label">Search Courses</label>
                            <input type="search" id="liveCourseSearch" name="q" class="form-control"
                                   value="<c:out value='${searchQuery}'/>"
                                   placeholder="Search by course name, category, or instructor...">
                        </div>

                        <div>
                            <label for="categoryFilter" class="form-label">Category</label>
                            <select id="categoryFilter" name="category" class="form-select">
                                <option value="ALL">All Categories</option>
                                <c:forEach var="cat" items="${categories}">
                                    <option value="<c:out value='${cat}'/>" ${selectedCategory == cat ? 'selected' : ''}>
                                        <c:out value="${cat}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>

                        <div>
                            <label for="levelFilter" class="form-label">Difficulty Level</label>
                            <select id="levelFilter" name="level" class="form-select">
                                <option value="ALL">All Levels</option>
                                <option value="Beginner" ${selectedLevel == 'Beginner' ? 'selected' : ''}>Beginner</option>
                                <option value="Intermediate" ${selectedLevel == 'Intermediate' ? 'selected' : ''}>Intermediate</option>
                                <option value="Advanced" ${selectedLevel == 'Advanced' ? 'selected' : ''}>Advanced</option>
                            </select>
                        </div>

                        <div style="display: flex; gap: 8px;">
                            <button type="submit" class="btn btn-primary">Search</button>
                            <a href="${pageContext.request.contextPath}/courses" class="btn btn-secondary">Reset</a>
                        </div>
                    </form>

                    <c:if test="${not empty categories}">
                        <div class="category-tabs" role="group" aria-label="Quick Category Filters">
                            <button type="button" class="filter-tab ${empty selectedCategory or selectedCategory == 'ALL' ? 'active' : ''}" data-quick-category="ALL">
                                All Subjects
                            </button>
                            <c:forEach var="cat" items="${categories}">
                                <button type="button" class="filter-tab ${selectedCategory == cat ? 'active' : ''}" data-quick-category="<c:out value='${cat}'/>">
                                    <c:out value="${cat}"/>
                                </button>
                            </c:forEach>
                        </div>
                    </c:if>
                </div>

                <c:choose>
                    <c:when test="${not empty courses}">
                        <div class="course-grid">
                            <c:forEach var="course" items="${courses}">
                                <c:set var="isEnrolled" value="${enrolledCourseIds != null and enrolledCourseIds.contains(course.id)}"/>
                                <article class="course-card"
                                         data-course-card
                                         data-course-name="<c:out value='${course.courseName}'/>"
                                         data-course-category="<c:out value='${course.category}'/>"
                                         data-course-instructor="<c:out value='${course.instructor}'/>"
                                         data-course-level="<c:out value='${course.level}'/>">
                                    <div class="course-card-band ${course.status == 'UPCOMING' ? 'course-card-band--upcoming' : ''}"></div>
                                    <div class="course-card-body">
                                        <div class="meta-line">
                                            <span><c:out value="${course.category}"/></span>
                                            <span class="meta-sep" aria-hidden="true">&middot;</span>
                                            <span><c:out value="${course.level}"/></span>
                                            <span class="meta-sep" aria-hidden="true">&middot;</span>
                                            <span><c:out value="${course.duration}"/></span>
                                            <span class="meta-sep" aria-hidden="true">&middot;</span>
                                            <c:choose>
                                                <c:when test="${isEnrolled}">
                                                    <span class="status-text status-text--completed">Enrolled</span>
                                                </c:when>
                                                <c:when test="${course.status == 'ACTIVE'}">
                                                    <span class="status-text status-text--active">Open</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="status-text status-text--upcoming">Upcoming</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </div>

                                        <h2 class="course-card-title">
                                            <a href="${pageContext.request.contextPath}/course-details?id=${course.id}">
                                                <c:out value="${course.courseName}"/>
                                            </a>
                                        </h2>

                                        <p class="course-card-desc"><c:out value="${course.description}"/></p>

                                        <div class="course-card-footer">
                                            <span class="instructor-label">
                                                <c:out value="${course.instructor}"/> &middot; <span class="tabular-nums"><c:out value="${course.enrolledCount}"/></span> enrolled
                                            </span>
                                            <a href="${pageContext.request.contextPath}/course-details?id=${course.id}" class="btn btn-secondary btn-sm">
                                                ${isEnrolled ? 'Continue' : 'Details'}
                                            </a>
                                        </div>
                                    </div>
                                </article>
                            </c:forEach>
                        </div>

                        <div id="liveEmptyState" class="empty-state" style="display: none; margin-top: 24px;">
                            <h3>No matching courses</h3>
                            <p>Try clearing your search term or selecting a different subject category.</p>
                            <a href="${pageContext.request.contextPath}/courses" class="btn btn-secondary">Show All Courses</a>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="empty-state">
                            <h3>No courses found</h3>
                            <p>No courses matched your filter criteria. Reset filters to view the full catalog.</p>
                            <a href="${pageContext.request.contextPath}/courses" class="btn btn-primary">Reset Filters</a>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </section>
    </main>

    <jsp:include page="/WEB-INF/views/footer.jsp"/>
</body>
</html>
