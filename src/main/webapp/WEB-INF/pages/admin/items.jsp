<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<t:pageTemplate pageTitle="Manage Menu Items - ULBS Food Court">
    <h1 class="h3 mb-4">Manage Menu Items</h1>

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

    <form method="POST" action="${pageContext.request.contextPath}/admin/Items">
        <div class="mb-3 d-flex gap-2">
            <a class="btn btn-primary" href="${pageContext.request.contextPath}/admin/AddItem">Add Item</a>
            <button class="btn btn-danger" type="submit">Delete Items</button>
        </div>

        <c:choose>
            <c:when test="${empty items}">
                <div class="alert alert-info" role="alert">
                    No menu items found.
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-responsive">
                    <table class="table table-bordered table-hover align-middle">
                        <thead class="table-light">
                        <tr>
                            <th style="width: 45px;"></th>
                            <th>Name</th>
                            <th>Category</th>
                            <th class="text-end">Price</th>
                            <th class="text-center">Stock</th>
                            <th class="text-end">Action</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="item" items="${items}">
                            <tr>
                                <td class="text-center">
                                    <input class="form-check-input" type="checkbox" name="item_ids" value="${item.id}">
                                </td>
                                <td>
                                    <div class="fw-semibold"><c:out value="${item.name}" /></div>
                                    <c:if test="${not empty item.description}">
                                        <small class="text-muted"><c:out value="${item.description}" /></small>
                                    </c:if>
                                </td>
                                <td><c:out value="${item.categoryName}" /></td>
                                <td class="text-end">
                                    <fmt:formatNumber value="${item.price}" minFractionDigits="2" maxFractionDigits="2" /> RON
                                </td>
                                <td class="text-center">
                                    <c:choose>
                                        <c:when test="${item.stock > 0}">
                                            <span class="badge bg-success">${item.stock}</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge bg-danger">0</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="text-end">
                                    <a class="btn btn-secondary btn-sm"
                                       href="${pageContext.request.contextPath}/admin/EditItem?id=${item.id}">
                                        Edit
                                    </a>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </form>
</t:pageTemplate>
