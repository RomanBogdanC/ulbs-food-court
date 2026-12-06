<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<t:pageTemplate pageTitle="Manage Categories - ULBS Food Court">
    <h1 class="h3 mb-4">Manage Categories</h1>

    <c:if test="${not empty adminMessage}">
        <div class="alert alert-success" role="alert">
            <c:out value="${adminMessage}" />
        </div>
    </c:if>

    <c:if test="${not empty adminError}">
        <div class="alert alert-danger" role="alert">
            <c:out value="${adminError}" />
        </div>
    </c:if>

    <div class="card mb-4">
        <div class="card-body">
            <h2 class="h5 mb-3">Add New Category</h2>
            <form class="needs-validation row g-3 align-items-start" novalidate
                  method="POST" action="${pageContext.request.contextPath}/admin/Categories">
                <input type="hidden" name="action" value="add">
                <div class="col-md-6">
                    <input type="text" class="form-control" id="categoryName" name="name"
                           placeholder="Category name (e.g. Desserts)" required>
                    <div class="invalid-feedback">
                        Category name is required.
                    </div>
                </div>
                <div class="col-auto">
                    <button type="submit" class="btn btn-primary">Add Category</button>
                </div>
            </form>
        </div>
    </div>

    <c:choose>
        <c:when test="${empty categories}">
            <div class="alert alert-info" role="alert">
                No categories found.
            </div>
        </c:when>
        <c:otherwise>
            <div class="table-responsive">
                <table class="table table-bordered table-hover align-middle">
                    <thead class="table-light">
                    <tr>
                        <th style="width: 80px;">ID</th>
                        <th>Name</th>
                        <th class="text-end" style="width: 140px;">Action</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="category" items="${categories}">
                        <tr>
                            <td>${category.id}</td>
                            <td><c:out value="${category.name}" /></td>
                            <td class="text-end">
                                <form method="POST" action="${pageContext.request.contextPath}/admin/Categories" class="d-inline">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="categoryId" value="${category.id}">
                                    <button type="submit" class="btn btn-outline-danger btn-sm">Delete</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</t:pageTemplate>
