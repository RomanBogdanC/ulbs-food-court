package com.ulbs.foodcourt.filters;

import com.ulbs.foodcourt.common.StaffUserDto;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebFilter(urlPatterns = {"/admin/*", "/kitchen/*"})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        HttpSession session = httpRequest.getSession(false);
        StaffUserDto loggedUser = (session != null)
                ? (StaffUserDto) session.getAttribute("loggedUser")
                : null;

        if (loggedUser == null) {
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/Login");
            return;
        }

        String contextPath = httpRequest.getContextPath();
        String path = httpRequest.getRequestURI().substring(contextPath.length());
        String role = loggedUser.getRole();

        if (path.startsWith("/admin/") && !"MANAGER".equals(role)) {
            httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied.");
            return;
        }

        if (path.startsWith("/kitchen/") && !"KITCHEN".equals(role) && !"MANAGER".equals(role)) {
            httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied.");
            return;
        }

        chain.doFilter(request, response);
    }
}
