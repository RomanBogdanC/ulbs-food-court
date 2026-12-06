<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<t:pageTemplate pageTitle="Kitchen Orders - ULBS Food Court">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <h1 class="h3 mb-0">Kitchen Active Orders</h1>
        <a href="${pageContext.request.contextPath}/kitchen/Orders" class="btn btn-outline-secondary btn-sm">
            Refresh
        </a>
    </div>

    <c:if test="${not empty kitchenMessage}">
        <div class="alert alert-success" role="alert">
            <c:out value="${kitchenMessage}" />
        </div>
    </c:if>

    <c:if test="${not empty kitchenError}">
        <div class="alert alert-danger" role="alert">
            <c:out value="${kitchenError}" />
        </div>
    </c:if>

    <c:choose>
        <c:when test="${empty orders}">
            <div class="alert alert-info" role="alert">
                No active orders right now.
            </div>
        </c:when>
        <c:otherwise>
            <div class="table-responsive">
                <table class="table table-bordered table-hover align-middle">
                    <thead class="table-light">
                    <tr>
                        <th>Order #</th>
                        <th>Time</th>
                        <th>Items</th>
                        <th>Status</th>
                        <th class="text-end">Action</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="order" items="${orders}">
                        <tr>
                            <td class="fw-bold">#${order.id}</td>
                            <td><c:out value="${formattedDates[order.id]}" /></td>
                            <td>
                                <ul class="list-unstyled mb-0">
                                    <c:forEach var="item" items="${order.items}">
                                        <li>
                                            <strong>${item.quantity}x</strong>
                                            <c:out value="${item.itemName}" />
                                        </li>
                                    </c:forEach>
                                </ul>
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
                            <td class="text-end">
                                <form method="POST" action="${pageContext.request.contextPath}/kitchen/Orders" class="d-inline">
                                    <input type="hidden" name="orderId" value="${order.id}">
                                    <c:choose>
                                        <c:when test="${order.status eq 'NEW'}">
                                            <input type="hidden" name="newStatus" value="PREPARING">
                                            <button type="submit" class="btn btn-warning btn-sm">Start Preparing</button>
                                        </c:when>
                                        <c:when test="${order.status eq 'PREPARING'}">
                                            <input type="hidden" name="newStatus" value="READY">
                                            <button type="submit" class="btn btn-success btn-sm">Mark Ready</button>
                                        </c:when>
                                        <c:when test="${order.status eq 'READY'}">
                                            <input type="hidden" name="newStatus" value="PICKED_UP">
                                            <button type="submit" class="btn btn-outline-secondary btn-sm">Mark Picked Up</button>
                                        </c:when>
                                    </c:choose>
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
