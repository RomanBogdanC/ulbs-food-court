package com.ulbs.foodcourt.servlets.admin;

import com.ulbs.foodcourt.common.OrderDto;
import com.ulbs.foodcourt.ejb.OrderBean;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "AdminOrdersServlet", value = "/admin/Orders")
public class AdminOrdersServlet extends HttpServlet {

    private static final int PAGE_SIZE = 5;
    private static final DateTimeFormatter ORDER_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @Inject
    private OrderBean orderBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String dateParam = request.getParameter("date");
        String sortParam = request.getParameter("sort");
        String pageParam = request.getParameter("page");

        LocalDate filterDate = null;
        if (dateParam != null && !dateParam.isBlank()) {
            try {
                filterDate = LocalDate.parse(dateParam.trim());
            } catch (DateTimeParseException ignored) {
            }
        }

        String sort = "asc".equalsIgnoreCase(sortParam) ? "asc" : "desc";

        int currentPage = 1;
        if (pageParam != null && !pageParam.isBlank()) {
            try {
                currentPage = Math.max(1, Integer.parseInt(pageParam.trim()));
            } catch (NumberFormatException ignored) {
            }
        }

        Long totalOrdersResult = orderBean.countOrders(filterDate);
        long totalOrders = totalOrdersResult != null ? totalOrdersResult : 0L;
        int totalPages = (int) Math.max(1, Math.ceil((double) totalOrders / PAGE_SIZE));
        if (currentPage > totalPages) {
            currentPage = totalPages;
        }

        List<OrderDto> orders = orderBean.findOrdersPaginated(filterDate, sort, currentPage, PAGE_SIZE);
        Map<Long, String> formattedDates = new HashMap<>();
        for (OrderDto order : orders) {
            String formatted = order.getOrderDate() != null
                    ? order.getOrderDate().format(ORDER_DATE_FORMAT)
                    : "";
            formattedDates.put(order.getId(), formatted);
        }

        request.setAttribute("activePage", "AdminOrders");
        request.setAttribute("orders", orders);
        request.setAttribute("formattedDates", formattedDates);
        request.setAttribute("selectedDate", filterDate != null ? filterDate.toString() : "");
        request.setAttribute("selectedSort", sort);
        request.setAttribute("currentPage", currentPage);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalOrders", totalOrders);

        request.getRequestDispatcher("/WEB-INF/pages/admin/orders.jsp").forward(request, response);
    }
}
