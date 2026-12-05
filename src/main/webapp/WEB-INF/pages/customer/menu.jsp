<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<t:pageTemplate pageTitle="Menu - ULBS Food Court">
    <div class="d-flex justify-content-between align-items-center mb-3">
        <h1 class="mb-0">Food Court Menu</h1>
        <a href="${pageContext.request.contextPath}/Cart" class="btn btn-outline-dark">
            View Cart
            <c:if test="${not empty sessionScope.cartCount and sessionScope.cartCount > 0}">
                <span class="badge bg-warning text-dark ms-1">${sessionScope.cartCount}</span>
            </c:if>
        </a>
    </div>

    <c:if test="${not empty menuMessage}">
        <div class="alert alert-success alert-dismissible fade show" role="alert">
            <c:out value="${menuMessage}" />
            <a href="${pageContext.request.contextPath}/Cart" class="alert-link ms-2">Go to Cart</a>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
    </c:if>

    <c:if test="${not empty menuWarning}">
        <div class="alert alert-warning alert-dismissible fade show" role="alert">
            <c:out value="${menuWarning}" />
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
    </c:if>

    <div class="mb-4 d-flex flex-wrap gap-2">
        <a href="${pageContext.request.contextPath}/Menu"
           class="btn ${empty selectedCategoryId ? 'btn-primary' : 'btn-outline-primary'}">
            All
        </a>
        <c:forEach var="category" items="${categories}">
            <a href="${pageContext.request.contextPath}/Menu?categoryId=${category.id}"
               class="btn ${selectedCategoryId eq category.id ? 'btn-primary' : 'btn-outline-primary'}">
                <c:out value="${category.name}" />
            </a>
        </c:forEach>
    </div>

    <c:choose>
        <c:when test="${empty items}">
            <div class="alert alert-info">No menu items available in this category.</div>
        </c:when>
        <c:otherwise>
            <div class="row row-cols-1 row-cols-md-3 g-4">
                <c:forEach var="item" items="${items}">
                    <div class="col">
                        <div class="card h-100 shadow-sm">
                            <c:if test="${not empty item.imageUrl}">
                                <img src="${item.imageUrl}" class="card-img-top"
                                     alt="${item.name}" style="height: 200px; object-fit: cover;">
                            </c:if>
                            <div class="card-body d-flex flex-column">
                                <div class="d-flex justify-content-between align-items-start mb-1">
                                    <h5 class="card-title mb-0"><c:out value="${item.name}" /></h5>
                                    <c:choose>
                                        <c:when test="${item.stock > 0}">
                                            <span class="badge bg-success">In Stock: ${item.stock}</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge bg-danger">Out of Stock</span>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                                <c:if test="${not empty item.categoryName}">
                                    <p class="text-muted small mb-2"><c:out value="${item.categoryName}" /></p>
                                </c:if>
                                <p class="fs-5 fw-bold text-primary mt-auto mb-0">
                                    <fmt:formatNumber value="${item.price}" minFractionDigits="2" maxFractionDigits="2" /> RON
                                </p>
                            </div>
                            <div class="card-footer bg-white d-flex justify-content-between align-items-center gap-2">
                                <a href="${pageContext.request.contextPath}/ItemDetail?id=${item.id}"
                                   class="btn btn-outline-secondary btn-sm">Details</a>

                                <form method="POST" action="${pageContext.request.contextPath}/Cart" class="m-0">
                                    <input type="hidden" name="action" value="add">
                                    <input type="hidden" name="itemId" value="${item.id}">
                                    <input type="hidden" name="quantity" value="1">
                                    <c:if test="${not empty selectedCategoryId}">
                                        <input type="hidden" name="categoryId" value="${selectedCategoryId}">
                                    </c:if>
                                    <button type="submit" class="btn btn-primary btn-sm"
                                            <c:if test="${item.stock == 0}">disabled</c:if>>
                                        Add to Cart
                                    </button>
                                </form>
                            </div>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</t:pageTemplate>
