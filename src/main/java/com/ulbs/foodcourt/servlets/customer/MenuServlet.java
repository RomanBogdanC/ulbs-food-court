package com.ulbs.foodcourt.servlets.customer;

import com.ulbs.foodcourt.common.CategoryDto;
import com.ulbs.foodcourt.common.MenuItemDto;
import com.ulbs.foodcourt.ejb.MenuBean;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "MenuServlet", value = "/Menu")
public class MenuServlet extends HttpServlet {

    @Inject
    private MenuBean menuBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<CategoryDto> categories = menuBean.findAllCategories();
        String categoryIdParam = request.getParameter("categoryId");

        Long selectedCategoryId = null;
        List<MenuItemDto> items;

        if (categoryIdParam != null && !categoryIdParam.isBlank()) {
            try {
                selectedCategoryId = Long.parseLong(categoryIdParam.trim());
                items = menuBean.findItemsByCategory(selectedCategoryId);
            } catch (NumberFormatException e) {
                items = menuBean.findAllItems();
            }
        } else {
            items = menuBean.findAllItems();
        }

        HttpSession session = request.getSession(false);
        if (session != null) {
            Object menuMessage = session.getAttribute("menuMessage");
            if (menuMessage != null) {
                request.setAttribute("menuMessage", menuMessage);
                session.removeAttribute("menuMessage");
            }
            Object menuWarning = session.getAttribute("menuWarning");
            if (menuWarning != null) {
                request.setAttribute("menuWarning", menuWarning);
                session.removeAttribute("menuWarning");
            }
        }

        request.setAttribute("activePage", "Menu");
        request.setAttribute("categories", categories);
        request.setAttribute("items", items);
        request.setAttribute("selectedCategoryId", selectedCategoryId);

        request.getRequestDispatcher("/WEB-INF/pages/customer/menu.jsp").forward(request, response);
    }
}
