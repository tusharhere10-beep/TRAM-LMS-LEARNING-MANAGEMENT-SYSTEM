<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${formMode == 'edit' ? 'Edit Course' : 'Add New Course'} — TRAM LMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <jsp:include page="/WEB-INF/views/navbar.jsp">
        <jsp:param name="activeNav" value="${formMode == 'edit' ? 'admin' : 'addCourse'}"/>
    </jsp:include>

    <main>
        <section class="page-banner">
            <div class="container page-banner-row">
                <div>
                    <h1>${formMode == 'edit' ? 'Edit Course' : 'Add New Course'}</h1>
                    <p>${formMode == 'edit' ? 'Update course details, availability status, and syllabus modules.' : 'Publish a new course to the Online LMS catalog.'}</p>
                </div>
                <a href="${pageContext.request.contextPath}/admin/dashboard" class="btn btn-secondary">Back to Admin Console</a>
            </div>
        </section>

        <section class="page-section page-section--tight">
            <div class="container" style="max-width: 820px;">
                <c:if test="${not empty param.success}">
                    <div class="alert alert-success" role="status"><c:out value="${param.success}"/></div>
                </c:if>
                <c:if test="${not empty param.error}">
                    <div class="alert alert-error" role="alert"><c:out value="${param.error}"/></div>
                </c:if>
                <c:if test="${not empty requestScope.errorMessage}">
                    <div class="alert alert-error" role="alert"><c:out value="${requestScope.errorMessage}"/></div>
                </c:if>

                <div class="surface-panel">
                    <form action="${pageContext.request.contextPath}${formMode == 'edit' ? '/admin/course/edit' : '/admin/course/add'}"
                          method="post" data-validate="course" novalidate>
                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                        <c:if test="${formMode == 'edit'}">
                            <input type="hidden" name="id" value="${course.id}"/>
                        </c:if>

                        <div class="form-group">
                            <label for="courseName" class="form-label">Course Title</label>
                            <input type="text" id="courseName" name="courseName" class="form-control"
                                   value="<c:out value='${course.courseName}'/>"
                                   placeholder="e.g. Core Java & Object-Oriented Programming" required>
                            <span id="courseNameError" class="field-error"></span>
                        </div>

                        <div class="form-grid-2">
                            <div class="form-group">
                                <label for="instructor" class="form-label">Instructor Name</label>
                                <input type="text" id="instructor" name="instructor" class="form-control"
                                       value="<c:out value='${course.instructor}'/>"
                                       placeholder="e.g. Prof. R. K. Sharma" required>
                                <span id="instructorError" class="field-error"></span>
                            </div>

                            <div class="form-group">
                                <label for="category" class="form-label">Category</label>
                                <input type="text" id="category" name="category" class="form-control"
                                       value="<c:out value='${course.category}'/>"
                                       placeholder="e.g. Programming, Web Development, Database" required>
                                <span id="categoryError" class="field-error"></span>
                            </div>
                        </div>

                        <div class="form-grid-2">
                            <div class="form-group">
                                <label for="duration" class="form-label">Duration</label>
                                <input type="text" id="duration" name="duration" class="form-control"
                                       value="<c:out value='${course.duration}'/>"
                                       placeholder="e.g. 8 Weeks" required>
                                <span id="durationError" class="field-error"></span>
                            </div>

                            <div class="form-group">
                                <label for="level" class="form-label">Difficulty Level</label>
                                <select id="level" name="level" class="form-select">
                                    <option value="Beginner" ${course.level == 'Beginner' ? 'selected' : ''}>Beginner</option>
                                    <option value="Intermediate" ${course.level == 'Intermediate' ? 'selected' : ''}>Intermediate</option>
                                    <option value="Advanced" ${course.level == 'Advanced' ? 'selected' : ''}>Advanced</option>
                                </select>
                            </div>
                        </div>

                        <div class="form-group">
                            <label for="status" class="form-label">Enrollment Status</label>
                            <select id="status" name="status" class="form-select">
                                <option value="ACTIVE" ${course.status == 'ACTIVE' ? 'selected' : ''}>ACTIVE (Open for Enrollment)</option>
                                <option value="UPCOMING" ${course.status == 'UPCOMING' ? 'selected' : ''}>UPCOMING (Preview Only)</option>
                                <option value="ARCHIVED" ${course.status == 'ARCHIVED' ? 'selected' : ''}>ARCHIVED (Hidden from Catalog)</option>
                            </select>
                        </div>

                        <div class="form-group">
                            <label for="description" class="form-label">Course Description</label>
                            <textarea id="description" name="description" class="form-textarea"
                                      placeholder="Provide a clear summary of topics covered and learning outcomes (minimum 20 characters)..." required><c:out value="${course.description}"/></textarea>
                            <span id="descriptionError" class="field-error"></span>
                        </div>

                        <div style="display: flex; gap: 12px; justify-content: flex-end;">
                            <a href="${pageContext.request.contextPath}/admin/dashboard" class="btn btn-secondary">Cancel</a>
                            <button type="submit" class="btn btn-primary">
                                ${formMode == 'edit' ? 'Save Changes' : 'Publish Course'}
                            </button>
                        </div>
                    </form>
                </div>

                <c:if test="${formMode == 'edit'}">
                    <div class="surface-panel" style="margin-top: 28px;">
                        <h2 style="font-size: 1.2rem; margin-bottom: 14px;">Syllabus Modules</h2>

                        <c:choose>
                            <c:when test="${not empty syllabus}">
                                <ul class="syllabus-list" style="margin-bottom: 24px;">
                                    <c:forEach var="item" items="${syllabus}">
                                        <li class="syllabus-item">
                                            <div>
                                                <div class="syllabus-order">Module <c:out value="${item.moduleOrder}"/></div>
                                                <div class="syllabus-topic"><c:out value="${item.topic}"/></div>
                                                <p class="syllabus-desc"><c:out value="${item.description}"/></p>
                                            </div>
                                            <form action="${pageContext.request.contextPath}/admin/course/content/delete" method="post" class="inline-form">
                                                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                                                <input type="hidden" name="courseId" value="${course.id}"/>
                                                <input type="hidden" name="contentId" value="${item.id}"/>
                                                <button type="submit" class="btn btn-danger btn-sm">Remove</button>
                                            </form>
                                        </li>
                                    </c:forEach>
                                </ul>
                            </c:when>
                            <c:otherwise>
                                <p style="margin-bottom: 20px;">No syllabus modules added yet.</p>
                            </c:otherwise>
                        </c:choose>

                        <h3 style="font-size: 1rem; margin-bottom: 14px;">Add Syllabus Module</h3>
                        <form action="${pageContext.request.contextPath}/admin/course/content/add" method="post">
                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                            <input type="hidden" name="courseId" value="${course.id}"/>

                            <div class="form-grid-2">
                                <div class="form-group">
                                    <label for="topic" class="form-label">Module Topic</label>
                                    <input type="text" id="topic" name="topic" class="form-control" placeholder="e.g. JDBC PreparedStatement" required>
                                </div>
                                <div class="form-group">
                                    <label for="moduleOrder" class="form-label">Order</label>
                                    <input type="number" id="moduleOrder" name="moduleOrder" class="form-control" min="1" value="${syllabus != null ? syllabus.size() + 1 : 1}" required>
                                </div>
                            </div>

                            <div class="form-group">
                                <label for="contentDescription" class="form-label">Module Summary</label>
                                <input type="text" id="contentDescription" name="contentDescription" class="form-control" placeholder="Short summary of concepts covered" required>
                            </div>

                            <div class="form-group">
                                <label for="resourceLink" class="form-label">Study Resource URL (https://)</label>
                                <input type="url" id="resourceLink" name="resourceLink" class="form-control" placeholder="https://docs.oracle.com/..." required>
                            </div>

                            <button type="submit" class="btn btn-secondary">Add Module</button>
                        </form>
                    </div>
                </c:if>
            </div>
        </section>
    </main>

    <jsp:include page="/WEB-INF/views/footer.jsp"/>
</body>
</html>
