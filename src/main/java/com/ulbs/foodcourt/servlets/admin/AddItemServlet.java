package com.ulbs.foodcourt.servlets.admin;

import com.ulbs.foodcourt.common.CategoryDto;
import com.ulbs.foodcourt.ejb.MenuBean;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "AddItemServlet", value = "/admin/AddItem")
public class AddItemServlet extends HttpServlet {

    @Inject
    private MenuBean menuBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<CategoryDto> categories = menuBean.findAllCategories();
        request.setAttribute("activePage", "AdminItems");
        request.setAttribute("categories", categories);

        request.getRequestDispatcher("/WEB-INF/pages/admin/addItem.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String name = request.getParameter("name");
        String description = request.getParameter("description");
        String priceParam = request.getParameter("price");
        String stockParam = request.getParameter("stock");
        String imageUrl = request.getParameter("imageUrl");
        String categoryIdParam = request.getParameter("categoryId");

        try {
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException("Item name is required.");
            }

            Double price = Double.parseDouble(priceParam.trim());
            Integer stock = Integer.parseInt(stockParam.trim());
            Long categoryId = Long.parseLong(categoryIdParam.trim());

            if (price < 0 || stock < 0) {
                throw new IllegalArgumentException("Price and stock must be non-negative.");
            }

            String cleanImageUrl = (imageUrl != null && !imageUrl.isBlank()) ? imageUrl.trim() : null;
            String cleanDescription = description != null ? description.trim() : "";

            menuBean.createItem(name.trim(), cleanDescription, price, stock, cleanImageUrl, categoryId);
            request.getSession(true).setAttribute("adminMessage", "Menu item added successfully.");
            response.sendRedirect(request.getContextPath() + "/admin/Items");
        } catch (Exception e) {
            request.setAttribute("activePage", "AdminItems");
            request.setAttribute("categories", menuBean.findAllCategories());
            request.setAttribute("errorMessage", "Please check the entered item details.");
            request.setAttribute("name", name);
            request.setAttribute("description", description);
            request.setAttribute("price", priceParam);
            request.setAttribute("stock", stockParam);
            request.setAttribute("imageUrl", imageUrl);
            request.setAttribute("selectedCategoryId", categoryIdParam);

            request.getRequestDispatcher("/WEB-INF/pages/admin/addItem.jsp").forward(request, response);
        }
    }
}
