<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<t:pageTemplate pageTitle="Admin Orders - ULBS Food Court">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <h1 class="h3 mb-0">Orders History</h1>
        <span class="text-muted">Total: ${totalOrders} order(s)</span>
    </div>

    <div class="card mb-4">
        <div class="card-body">
            <form method="GET" action="${pageContext.request.contextPath}/admin/Orders"
                  class="row g-3 align-items-end">
                <div class="col-md-4">
                    <label for="date" class="form-label">Filter by Day</label>
                    <input type="date" class="form-control" id="date" name="date"
                           value="<c:out value='${selectedDate}' />">
                </div>

                <div class="col-md-4">
                    <label for="sort" class="form-label">Sort by Date/Time</label>
                    <select class="form-select" id="sort" name="sort">
                        <option value="desc" ${selectedSort eq 'desc' ? 'selected' : ''}>Newest first (DESC)</option>
                        <option value="asc" ${selectedSort eq 'asc' ? 'selected' : ''}>Oldest first (ASC)</option>
                    </select>
                </div>

                <div class="col-md-4 d-flex gap-2">
                    <button type="submit" class="btn btn-primary">Filter</button>
                    <a href="${pageContext.request.contextPath}/admin/Orders" class="btn btn-outline-secondary">Clear</a>
                </div>
            </form>
        </div>
    </div>

    <c:choose>
        <c:when test="${empty orders}">
            <div class="alert alert-info" role="alert">
                No orders found for the selected criteria.
            </div>
        </c:when>
        <c:otherwise>
            <div class="table-responsive">
                <table class="table table-bordered table-hover align-middle">
                    <thead class="table-light">
                    <tr>
                        <th>ID</th>
                        <th>Date / Time</th>
                        <th>Items</th>
                        <th>Badge ID</th>
                        <th class="text-end">Subtotal</th>
                        <th class="text-end">Discount</th>
                        <th class="text-end">Final Total</th>
                        <th>Status</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="order" items="${orders}">
                        <tr>
                            <td class="fw-bold">#${order.id}</td>
                            <td><c:out value="${formattedDates[order.id]}" /></td>
                            <td>
                                <ul class="list-unstyled mb-0 small">
                                    <c:forEach var="item" items="${order.items}">
                                        <li>
                                            ${item.quantity}x <c:out value="${item.itemName}" />
                                        </li>
                                    </c:forEach>
                                </ul>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${not empty order.badgeCode}">
                                        <c:out value="${order.badgeCode}" />
                                    </c:when>
                                    <c:otherwise>
                                        <span class="text-muted">-</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td class="text-end">
                                <fmt:formatNumber value="${order.subtotal}" minFractionDigits="2" maxFractionDigits="2" /> RON
                            </td>
                            <td class="text-end text-success">
                                -<fmt:formatNumber value="${order.discountAmount}" minFractionDigits="2" maxFractionDigits="2" /> RON
                            </td>
                            <td class="text-end fw-semibold">
                                <fmt:formatNumber value="${order.finalTotal}" minFractionDigits="2" maxFractionDigits="2" /> RON
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${order.status eq 'NEW'}">
                                        <span class="badge bg-primary">NEW</span>
                                    </c:when>
                                    <c:when test="${order.status eq 'PREPARING'}">
                                        <span class="badge bg-warning text-dark">PREPARING</span>
                                    </c:when>
                                    <c:when test="${order.status eq 'READY'}">
                                        <span class="badge bg-success">READY</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge bg-secondary"><c:out value="${order.status}" /></span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>

            <nav aria-label="Orders pagination" class="mt-3">
                <ul class="pagination justify-content-center">
                    <c:url var="prevUrl" value="/admin/Orders">
                        <c:if test="${not empty selectedDate}">
                            <c:param name="date" value="${selectedDate}" />
                        </c:if>
                        <c:param name="sort" value="${selectedSort}" />
                        <c:param name="page" value="${currentPage - 1}" />
                    </c:url>
                    <li class="page-item ${currentPage <= 1 ? 'disabled' : ''}">
                        <a class="page-link" href="${prevUrl}">Previous</a>
                    </li>

                    <c:forEach begin="1" end="${totalPages}" var="p">
                        <c:url var="pageUrl" value="/admin/Orders">
                            <c:if test="${not empty selectedDate}">
                                <c:param name="date" value="${selectedDate}" />
                            </c:if>
                            <c:param name="sort" value="${selectedSort}" />
                            <c:param name="page" value="${p}" />
                        </c:url>
                        <li class="page-item ${p eq currentPage ? 'active' : ''}">
                            <a class="page-link" href="${pageUrl}">${p}</a>
                        </li>
                    </c:forEach>

                    <c:url var="nextUrl" value="/admin/Orders">
                        <c:if test="${not empty selectedDate}">
                            <c:param name="date" value="${selectedDate}" />
                        </c:if>
                        <c:param name="sort" value="${selectedSort}" />
                        <c:param name="page" value="${currentPage + 1}" />
                    </c:url>
                    <li class="page-item ${currentPage >= totalPages ? 'disabled' : ''}">
                        <a class="page-link" href="${nextUrl}">Next</a>
                    </li>
                </ul>
            </nav>
        </c:otherwise>
    </c:choose>
</t:pageTemplate>
