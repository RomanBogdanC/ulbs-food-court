<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<header class="no-print">
    <nav class="navbar navbar-expand-md navbar-dark fixed-top bg-dark">
        <div class="container">
            <a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/Menu">ULBS Food Court</a>
            <button class="navbar-toggler" type="button" data-bs-toggle="collapse"
                    data-bs-target="#mainNavbar" aria-controls="mainNavbar"
                    aria-expanded="false" aria-label="Toggle navigation">
                <span class="navbar-toggler-icon"></span>
            </button>

            <div class="collapse navbar-collapse" id="mainNavbar">
                <ul class="navbar-nav me-auto mb-2 mb-md-0">
                    <li class="nav-item">
                        <a class="nav-link ${activePage eq 'Menu' ? 'active' : ''}"
                           href="${pageContext.request.contextPath}/Menu">Menu</a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link ${activePage eq 'Cart' ? 'active' : ''}"
                           href="${pageContext.request.contextPath}/Cart">
                            Cart
                            <c:if test="${not empty sessionScope.cartCount and sessionScope.cartCount > 0}">
                                <span class="badge bg-warning text-dark ms-1">${sessionScope.cartCount}</span>
                            </c:if>
                        </a>
                    </li>
                    <c:if test="${not empty sessionScope.loggedUser and sessionScope.loggedUser.role eq 'MANAGER'}">
                        <li class="nav-item">
                            <a class="nav-link ${activePage eq 'AdminCategories' ? 'active' : ''}"
                               href="${pageContext.request.contextPath}/admin/Categories">Categories</a>
                        </li>
                        <li class="nav-item">
                            <a class="nav-link ${activePage eq 'AdminItems' ? 'active' : ''}"
                               href="${pageContext.request.contextPath}/admin/Items">Items</a>
                        </li>
                        <li class="nav-item">
                            <a class="nav-link ${activePage eq 'AdminOrders' ? 'active' : ''}"
                               href="${pageContext.request.contextPath}/admin/Orders">Orders</a>
                        </li>
                        <li class="nav-item">
                            <a class="nav-link ${activePage eq 'AdminStats' ? 'active' : ''}"
                               href="${pageContext.request.contextPath}/admin/Stats">Stats</a>
                        </li>
                    </c:if>
                    <c:if test="${not empty sessionScope.loggedUser and (sessionScope.loggedUser.role eq 'KITCHEN' or sessionScope.loggedUser.role eq 'MANAGER')}">
                        <li class="nav-item">
                            <a class="nav-link ${activePage eq 'Kitchen' ? 'active' : ''}"
                               href="${pageContext.request.contextPath}/kitchen/Orders">Kitchen</a>
                        </li>
                    </c:if>
                </ul>

                <ul class="navbar-nav">
                    <c:choose>
                        <c:when test="${empty sessionScope.loggedUser}">
                            <li class="nav-item">
                                <a class="nav-link ${activePage eq 'Login' ? 'active' : ''}"
                                   href="${pageContext.request.contextPath}/Login">Login</a>
                            </li>
                        </c:when>
                        <c:otherwise>
                            <li class="nav-item">
                                <span class="navbar-text me-3 text-light">
                                    <c:out value="${sessionScope.loggedUser.username}" />
                                </span>
                            </li>
                            <li class="nav-item">
                                <a class="nav-link" href="${pageContext.request.contextPath}/Logout">Logout</a>
                            </li>
                        </c:otherwise>
                    </c:choose>
                </ul>
            </div>
        </div>
    </nav>
</header>
