<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<t:pageTemplate pageTitle="Sales Statistics - ULBS Food Court">
    <h1 class="h3 mb-4">Daily Sales Statistics</h1>

    <div class="card mb-4">
        <div class="card-body">
            <form method="GET" action="${pageContext.request.contextPath}/admin/Stats"
                  class="row g-3 align-items-end">
                <div class="col-md-4">
                    <label for="date" class="form-label">Select Date</label>
                    <input type="date" class="form-control" id="date" name="date"
                           value="<c:out value='${selectedDate}' />" required>
                </div>
                <div class="col-md-4 d-flex gap-2">
                    <button type="submit" class="btn btn-primary">Show Stats</button>
                    <a href="${pageContext.request.contextPath}/admin/Stats" class="btn btn-outline-secondary">Today</a>
                </div>
            </form>
        </div>
    </div>

    <div class="card mb-4 border-primary">
        <div class="card-body d-flex justify-content-between align-items-center">
            <div>
                <h2 class="h5 mb-1">1. Total Sales</h2>
                <p class="text-muted mb-0">Date: <c:out value="${formattedSelectedDate}" /></p>
            </div>
            <div class="fs-3 fw-bold text-primary">
                <fmt:formatNumber value="${totalSales}" minFractionDigits="2" maxFractionDigits="2" /> RON
            </div>
        </div>
    </div>

    <div class="card mb-4">
        <div class="card-header bg-light">
            <h2 class="h5 mb-0">2. Sales by Menu Item (<c:out value="${formattedSelectedDate}" />)</h2>
        </div>
        <div class="card-body">
            <c:choose>
                <c:when test="${empty itemStats}">
                    <p class="text-muted mb-0">No items sold on this date.</p>
                </c:when>
                <c:otherwise>
                    <div class="table-responsive">
                        <table class="table table-bordered table-hover align-middle mb-0">
                            <thead class="table-light">
                            <tr>
                                <th>Item Name</th>
                                <th class="text-center">Quantity Sold</th>
                                <th class="text-end">Total Revenue</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="stat" items="${itemStats}">
                                <tr>
                                    <td><c:out value="${stat.itemName}" /></td>
                                    <td class="text-center">${stat.totalQuantity}</td>
                                    <td class="text-end">
                                        <fmt:formatNumber value="${stat.totalRevenue}" minFractionDigits="2" maxFractionDigits="2" /> RON
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <div class="card mb-4">
        <div class="card-header bg-light">
            <h2 class="h5 mb-0">3. Sales by Student / Professor Badge ID (<c:out value="${formattedSelectedDate}" />)</h2>
        </div>
        <div class="card-body">
            <c:choose>
                <c:when test="${empty badgeStats}">
                    <p class="text-muted mb-0">No orders with a student or professor badge on this date.</p>
                </c:when>
                <c:otherwise>
                    <div class="table-responsive">
                        <table class="table table-bordered table-hover align-middle mb-0">
                            <thead class="table-light">
                            <tr>
                                <th>Badge ID</th>
                                <th class="text-center">Orders</th>
                                <th class="text-end">Total Spent</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="stat" items="${badgeStats}">
                                <tr>
                                    <td class="fw-semibold"><c:out value="${stat.badgeCode}" /></td>
                                    <td class="text-center">${stat.orderCount}</td>
                                    <td class="text-end">
                                        <fmt:formatNumber value="${stat.totalSpent}" minFractionDigits="2" maxFractionDigits="2" /> RON
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</t:pageTemplate>
