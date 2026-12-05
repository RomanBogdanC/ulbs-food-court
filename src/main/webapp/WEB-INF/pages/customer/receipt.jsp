<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<t:pageTemplate pageTitle="Receipt #${order.id} - ULBS Food Court">
    <div class="row justify-content-center">
        <div class="col-md-8 col-lg-6">
            <div class="card shadow-sm">
                <div class="card-body p-4">
                    <div class="text-center border-bottom pb-3 mb-3">
                        <h3 class="mb-1">ULBS Food Court</h3>
                        <p class="text-muted mb-0">Self-Pickup Order Receipt</p>
                    </div>

                    <div class="row mb-3">
                        <div class="col-6">
                            <strong>Order #:</strong> ${order.id}<br>
                            <strong>Date:</strong> <c:out value="${formattedOrderDate}" />
                        </div>
                        <div class="col-6 text-end">
                            <strong>Status:</strong>
                            <span class="badge bg-primary"><c:out value="${order.status}" /></span><br>
                            <c:if test="${not empty order.badgeCode}">
                                <strong>Badge ID:</strong> <c:out value="${order.badgeCode}" />
                            </c:if>
                        </div>
                    </div>

                    <table class="table table-sm border-top">
                        <thead>
                        <tr>
                            <th>Item</th>
                            <th class="text-center">Qty</th>
                            <th class="text-end">Price</th>
                            <th class="text-end">Total</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="item" items="${order.items}">
                            <tr>
                                <td><c:out value="${item.itemName}" /></td>
                                <td class="text-center">${item.quantity}</td>
                                <td class="text-end">
                                    <fmt:formatNumber value="${item.unitPrice}" minFractionDigits="2" maxFractionDigits="2" />
                                </td>
                                <td class="text-end">
                                    <fmt:formatNumber value="${item.lineTotal}" minFractionDigits="2" maxFractionDigits="2" /> RON
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>

                    <div class="border-top pt-3">
                        <div class="d-flex justify-content-between mb-1">
                            <span>Subtotal:</span>
                            <span><fmt:formatNumber value="${order.subtotal}" minFractionDigits="2" maxFractionDigits="2" /> RON</span>
                        </div>
                        <div class="d-flex justify-content-between mb-1 text-success">
                            <span>Discount:</span>
                            <span>-<fmt:formatNumber value="${order.discountAmount}" minFractionDigits="2" maxFractionDigits="2" /> RON</span>
                        </div>
                        <div class="d-flex justify-content-between fs-5 fw-bold mt-2">
                            <span>Final Total:</span>
                            <span><fmt:formatNumber value="${order.finalTotal}" minFractionDigits="2" maxFractionDigits="2" /> RON</span>
                        </div>
                    </div>

                    <p class="text-center text-muted small mt-4 mb-0">
                        Thank you for your order! Please present Order #${order.id} at the pickup counter.
                    </p>
                </div>
            </div>

            <div class="d-flex justify-content-between mt-4 no-print">
                <button type="button" class="btn btn-outline-dark" onclick="window.print()">
                    Print Receipt
                </button>
                <a href="${pageContext.request.contextPath}/Menu" class="btn btn-primary">
                    New Order
                </a>
            </div>
        </div>
    </div>
</t:pageTemplate>
