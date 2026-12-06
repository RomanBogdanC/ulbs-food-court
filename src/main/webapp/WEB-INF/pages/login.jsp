<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<t:pageTemplate pageTitle="Staff Login - ULBS Food Court">
    <div class="row justify-content-center mt-4">
        <div class="col-md-6 col-lg-4">
            <div class="card shadow-sm">
                <div class="card-body p-4">
                    <h2 class="h4 mb-4 text-center">Staff Sign In</h2>

                    <c:if test="${not empty message}">
                        <div class="alert alert-warning" role="alert">
                            <c:out value="${message}" />
                        </div>
                    </c:if>

                    <form class="needs-validation" novalidate method="POST"
                          action="${pageContext.request.contextPath}/Login">
                        <div class="mb-3">
                            <label for="username" class="form-label">Username</label>
                            <input type="text" class="form-control" id="username" name="username"
                                   placeholder="Username" required autofocus>
                            <div class="invalid-feedback">
                                Username is required.
                            </div>
                        </div>

                        <div class="mb-4">
                            <label for="password" class="form-label">Password</label>
                            <input type="password" class="form-control" id="password" name="password"
                                   placeholder="Password" required>
                            <div class="invalid-feedback">
                                Password is required.
                            </div>
                        </div>

                        <button class="btn btn-primary w-100" type="submit">Sign In</button>
                    </form>
                </div>
            </div>
        </div>
    </div>
</t:pageTemplate>
