<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<header class="site-header">
    <div class="container navbar-inner">
        <a href="${pageContext.request.contextPath}/home" class="brand-mark">
            <span class="brand-icon" aria-hidden="true">T</span>
            <span>TRAM LMS</span>
        </a>

        <button type="button" id="navToggle" class="nav-toggle" aria-label="Toggle navigation" aria-expanded="false">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                <line x1="3" y1="6" x2="21" y2="6"></line>
                <line x1="3" y1="12" x2="21" y2="12"></line>
                <line x1="3" y1="18" x2="21" y2="18"></line>
            </svg>
        </button>

        <nav aria-label="Primary Navigation">
            <ul class="nav-links">
                <li>
                    <a href="${pageContext.request.contextPath}/home"
                       class="${param.activeNav == 'home' ? 'active' : ''}">Home</a>
                </li>
                <li>
                    <a href="${pageContext.request.contextPath}/courses"
                       class="${param.activeNav == 'courses' ? 'active' : ''}">Courses</a>
                </li>
                <c:choose>
                    <c:when test="${not empty sessionScope.user and sessionScope.user.admin}">
                        <li>
                            <a href="${pageContext.request.contextPath}/admin/dashboard"
                               class="${param.activeNav == 'admin' ? 'active' : ''}">Admin Console</a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/admin/course/add"
                               class="${param.activeNav == 'addCourse' ? 'active' : ''}">Add Course</a>
                        </li>
                    </c:when>
                    <c:when test="${not empty sessionScope.user and sessionScope.user.student}">
                        <li>
                            <a href="${pageContext.request.contextPath}/student/dashboard"
                               class="${param.activeNav == 'dashboard' ? 'active' : ''}">Dashboard</a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/my-courses"
                               class="${param.activeNav == 'myCourses' ? 'active' : ''}">My Courses</a>
                        </li>
                    </c:when>
                    <c:otherwise>
                        <li>
                            <a href="${pageContext.request.contextPath}/login"
                               class="${param.activeNav == 'login' ? 'active' : ''}">Sign In</a>
                        </li>
                    </c:otherwise>
                </c:choose>
            </ul>
        </nav>

        <div class="nav-actions">
            <c:choose>
                <c:when test="${not empty sessionScope.user}">
                    <span class="nav-user-name"><c:out value="${sessionScope.user.name}"/></span>
                    <form action="${pageContext.request.contextPath}/logout" method="post" class="inline-form">
                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                        <button type="submit" class="btn btn-secondary btn-sm">Sign Out</button>
                    </form>
                </c:when>
                <c:otherwise>
                    <a href="${pageContext.request.contextPath}/register" class="btn btn-primary btn-sm">Create Account</a>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</header>
