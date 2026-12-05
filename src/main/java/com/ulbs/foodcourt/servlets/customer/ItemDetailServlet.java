package com.ulbs.foodcourt.servlets.customer;

import com.ulbs.foodcourt.common.MenuItemDto;
import com.ulbs.foodcourt.ejb.MenuBean;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "ItemDetailServlet", value = "/ItemDetail")
public class ItemDetailServlet extends HttpServlet {

    @Inject
    private MenuBean menuBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isBlank()) {
            response.sendRedirect(request.getContextPath() + "/Menu");
            return;
        }

        Long id;
        try {
            id = Long.parseLong(idParam.trim());
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/Menu");
            return;
        }

        MenuItemDto item = menuBean.findItemById(id);
        if (item == null) {
            response.sendRedirect(request.getContextPath() + "/Menu");
            return;
        }

        request.setAttribute("activePage", "Menu");
        request.setAttribute("item", item);

        request.getRequestDispatcher("/WEB-INF/pages/customer/itemDetail.jsp").forward(request, response);
    }
}
