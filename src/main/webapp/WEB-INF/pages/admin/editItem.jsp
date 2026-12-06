<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<t:pageTemplate pageTitle="Edit Menu Item - ULBS Food Court">
    <h1 class="h3 mb-4">Edit Menu Item</h1>

    <c:if test="${not empty errorMessage}">
        <div class="alert alert-danger" role="alert">
            <c:out value="${errorMessage}" />
        </div>
    </c:if>

    <form class="needs-validation" novalidate method="POST"
          action="${pageContext.request.contextPath}/admin/EditItem">
        <input type="hidden" name="id" value="${item.id}">

        <div class="row g-3">
            <div class="col-md-6">
                <label for="name" class="form-label">Name</label>
                <input type="text" class="form-control" id="name" name="name"
                       value="<c:out value='${item.name}' />" required>
                <div class="invalid-feedback">
                    Item name is required.
                </div>
            </div>

            <div class="col-md-6">
                <label for="categoryId" class="form-label">Category</label>
                <select class="form-select" id="categoryId" name="categoryId" required>
                    <option value="">Choose...</option>
                    <c:forEach var="category" items="${categories}">
                        <option value="${category.id}"
                                ${item.categoryId eq category.id ? 'selected' : ''}>
                            <c:out value="${category.name}" />
                        </option>
                    </c:forEach>
                </select>
                <div class="invalid-feedback">
                    Please select a category.
                </div>
            </div>

            <div class="col-12">
                <label for="description" class="form-label">Description</label>
                <textarea class="form-control" id="description" name="description" rows="3"><c:out value="${item.description}" /></textarea>
            </div>

            <div class="col-md-4">
                <label for="price" class="form-label">Price (RON)</label>
                <input type="number" class="form-control" id="price" name="price"
                       step="0.01" min="0" value="${item.price}" required>
                <div class="invalid-feedback">
                    Valid price is required.
                </div>
            </div>

            <div class="col-md-4">
                <label for="stock" class="form-label">Stock</label>
                <input type="number" class="form-control" id="stock" name="stock"
                       min="0" value="${item.stock}" required>
                <div class="invalid-feedback">
                    Valid stock quantity is required.
                </div>
            </div>

            <div class="col-md-4">
                <label for="imageUrl" class="form-label">Image URL (optional)</label>
                <input type="text" class="form-control" id="imageUrl" name="imageUrl"
                       value="<c:out value='${item.imageUrl}' />" placeholder="https://...">
            </div>
        </div>

        <div class="mt-4 d-flex gap-2">
            <button type="submit" class="btn btn-primary">Save</button>
            <a href="${pageContext.request.contextPath}/admin/Items" class="btn btn-outline-secondary">Cancel</a>
        </div>
    </form>
</t:pageTemplate>
