package com.ulbs.foodcourt.servlets.admin;

import com.ulbs.foodcourt.common.CategoryDto;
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

@WebServlet(name = "AdminCategoriesServlet", value = "/admin/Categories")
public class AdminCategoriesServlet extends HttpServlet {

    @Inject
    private MenuBean menuBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<CategoryDto> categories = menuBean.findAllCategories();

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

        request.setAttribute("activePage", "AdminCategories");
        request.setAttribute("categories", categories);

        request.getRequestDispatcher("/WEB-INF/pages/admin/categories.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        HttpSession session = request.getSession(true);

        if ("add".equals(action)) {
            String name = request.getParameter("name");
            try {
                menuBean.createCategory(name);
                session.setAttribute("adminMessage", "Category added successfully.");
            } catch (Exception e) {
                session.setAttribute("adminError", extractErrorMessage(e, "Could not add category."));
            }
        } else if ("delete".equals(action)) {
            String categoryIdParam = request.getParameter("categoryId");
            if (categoryIdParam != null && !categoryIdParam.isBlank()) {
                try {
                    Long categoryId = Long.parseLong(categoryIdParam.trim());
                    menuBean.deleteCategory(categoryId);
                    session.setAttribute("adminMessage", "Category deleted successfully.");
                } catch (Exception e) {
                    session.setAttribute("adminError", extractErrorMessage(e, "Could not delete category."));
                }
            }
        }

        response.sendRedirect(request.getContextPath() + "/admin/Categories");
    }

    private String extractErrorMessage(Exception e, String fallback) {
        Throwable current = e;
        while (current.getCause() != null) {
            current = current.getCause();
            if (current instanceof IllegalArgumentException || current instanceof IllegalStateException) {
                return current.getMessage();
            }
        }
        return current.getMessage() != null && !current.getMessage().isBlank()
                ? current.getMessage()
                : fallback;
    }
}
