<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<t:pageTemplate pageTitle="${item.name} - ULBS Food Court">
    <div class="mb-3">
        <a href="${pageContext.request.contextPath}/Menu" class="btn btn-outline-secondary btn-sm">
            &larr; Back to Menu
        </a>
    </div>

    <div class="card shadow-sm">
        <div class="row g-0">
            <c:if test="${not empty item.imageUrl}">
                <div class="col-md-5">
                    <img src="${item.imageUrl}" class="img-fluid rounded-start h-100 w-100"
                         alt="${item.name}" style="max-height: 400px; object-fit: cover;">
                </div>
            </c:if>
            <div class="${not empty item.imageUrl ? 'col-md-7' : 'col-12'}">
                <div class="card-body p-4">
                    <c:if test="${not empty item.categoryName}">
                        <span class="badge bg-secondary mb-2"><c:out value="${item.categoryName}" /></span>
                    </c:if>
                    <h2 class="card-title"><c:out value="${item.name}" /></h2>
                    <p class="card-text text-muted mt-3">
                        <c:choose>
                            <c:when test="${not empty item.description}">
                                <c:out value="${item.description}" />
                            </c:when>
                            <c:otherwise>
                                No description available.
                            </c:otherwise>
                        </c:choose>
                    </p>

                    <div class="my-3">
                        <span class="fs-3 fw-bold text-primary me-3">
                            <fmt:formatNumber value="${item.price}" minFractionDigits="2" maxFractionDigits="2" /> RON
                        </span>
                        <c:choose>
                            <c:when test="${item.stock > 0}">
                                <span class="badge bg-success fs-6">In Stock: ${item.stock}</span>
                            </c:when>
                            <c:otherwise>
                                <span class="badge bg-danger fs-6">Out of Stock</span>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <form method="POST" action="${pageContext.request.contextPath}/Cart" class="row g-2 align-items-end mt-4">
                        <input type="hidden" name="action" value="add">
                        <input type="hidden" name="itemId" value="${item.id}">
                        <div class="col-auto">
                            <label for="quantity" class="form-label mb-1">Quantity</label>
                            <input type="number" id="quantity" name="quantity" class="form-control"
                                   value="1" min="1" max="${item.stock > 0 ? item.stock : 1}"
                                   style="width: 90px;"
                                   <c:if test="${item.stock == 0}">disabled</c:if>>
                        </div>
                        <div class="col-auto">
                            <button type="submit" class="btn btn-primary"
                                    <c:if test="${item.stock == 0}">disabled</c:if>>
                                Add to Cart
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</t:pageTemplate>
