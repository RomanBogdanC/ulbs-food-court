<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<t:pageTemplate pageTitle="Payment - ULBS Food Court">
    <div class="row justify-content-center">
        <div class="col-md-8 col-lg-6">
            <div class="card shadow-sm">
                <div class="card-header bg-dark text-white">
                    <h4 class="mb-0">Simulated Digital Payment</h4>
                </div>
                <div class="card-body">
                    <p class="text-muted">
                        Review your order summary below and confirm your simulated kiosk payment.
                    </p>

                    <table class="table table-sm mb-3">
                        <thead>
                        <tr>
                            <th>Item</th>
                            <th class="text-center">Qty</th>
                            <th class="text-end">Total</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="cartItem" items="${cartItems}">
                            <tr>
                                <td><c:out value="${cartItem.name}" /></td>
                                <td class="text-center">${cartItem.quantity}</td>
                                <td class="text-end">
                                    <fmt:formatNumber value="${cartItem.lineTotal}" minFractionDigits="2" maxFractionDigits="2" /> RON
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>

                    <div class="d-flex justify-content-between mb-1">
                        <span>Subtotal:</span>
                        <span><fmt:formatNumber value="${subtotal}" minFractionDigits="2" maxFractionDigits="2" /> RON</span>
                    </div>
                    <div class="d-flex justify-content-between mb-1 text-success">
                        <span>
                            Discount
                            <c:if test="${not empty appliedBadgeCode}">
                                (<c:out value="${appliedBadgeCode}" />)
                            </c:if>:
                        </span>
                        <span>-<fmt:formatNumber value="${discountAmount}" minFractionDigits="2" maxFractionDigits="2" /> RON</span>
                    </div>
                    <hr>
                    <div class="d-flex justify-content-between fs-4 fw-bold mb-4">
                        <span>Total to Pay:</span>
                        <span class="text-success">
                            <fmt:formatNumber value="${finalTotal}" minFractionDigits="2" maxFractionDigits="2" /> RON
                        </span>
                    </div>

                    <div class="d-flex justify-content-between align-items-center">
                        <a href="${pageContext.request.contextPath}/Cart" class="btn btn-outline-secondary">
                            &larr; Back to Cart
                        </a>
                        <form method="POST" action="${pageContext.request.contextPath}/Checkout" class="m-0">
                            <button type="submit" class="btn btn-success btn-lg">
                                Finalize Payment
                            </button>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    </div>
</t:pageTemplate>
