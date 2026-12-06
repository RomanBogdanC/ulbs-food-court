package com.ulbs.foodcourt.servlets.auth;

import com.ulbs.foodcourt.common.StaffUserDto;
import com.ulbs.foodcourt.ejb.AuthBean;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet(name = "LoginServlet", value = "/Login")
public class LoginServlet extends HttpServlet {

    @Inject
    private AuthBean authBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute("activePage", "Login");
        request.getRequestDispatcher("/WEB-INF/pages/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        StaffUserDto user = authBean.authenticate(username, password);
        if (user == null) {
            request.setAttribute("activePage", "Login");
            request.setAttribute("message", "Username or password incorrect");
            request.getRequestDispatcher("/WEB-INF/pages/login.jsp").forward(request, response);
            return;
        }

        HttpSession session = request.getSession(true);
        session.setAttribute("loggedUser", user);

        if ("MANAGER".equals(user.getRole())) {
            response.sendRedirect(request.getContextPath() + "/admin/Items");
        } else if ("KITCHEN".equals(user.getRole())) {
            response.sendRedirect(request.getContextPath() + "/kitchen/Orders");
        } else {
            response.sendRedirect(request.getContextPath() + "/Menu");
        }
    }
}
