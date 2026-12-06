package com.ulbs.foodcourt.servlets.admin;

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
import java.util.ArrayList;
import java.util.List;

@WebServlet(name = "AdminItemsServlet", value = "/admin/Items")
public class AdminItemsServlet extends HttpServlet {

    @Inject
    private MenuBean menuBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<MenuItemDto> items = menuBean.findAllItems();

        HttpSession session = request.getSession(false);
        if (session != null) {
            Object message = session.getAttribute("adminMessage");
            if (message != null) {
                request.setAttribute("adminMessage", message);
                session.removeAttribute("adminMessage");
            }
            Object error = session.getAttribute("adminError");
            if (error != null) {
                request.setAttribute("adminError", error);
                session.removeAttribute("adminError");
            }
        }

        request.setAttribute("activePage", "AdminItems");
        request.setAttribute("items", items);

        request.getRequestDispatcher("/WEB-INF/pages/admin/items.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String[] itemIdsAsString = request.getParameterValues("item_ids");
        HttpSession session = request.getSession(true);

        if (itemIdsAsString != null && itemIdsAsString.length > 0) {
            List<Long> itemIds = new ArrayList<>();
            for (String itemIdAsString : itemIdsAsString) {
                try {
                    itemIds.add(Long.parseLong(itemIdAsString.trim()));
                } catch (NumberFormatException ignored) {
                }
            }

            if (!itemIds.isEmpty()) {
                menuBean.deleteItemsByIds(itemIds);
                session.setAttribute("adminMessage", "Selected menu items deleted.");
            }
        }

        response.sendRedirect(request.getContextPath() + "/admin/Items");
    }
}
