package com.ulbs.foodcourt.servlets.kitchen;

import com.ulbs.foodcourt.common.OrderDto;
import com.ulbs.foodcourt.ejb.OrderBean;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "KitchenOrdersServlet", value = "/kitchen/Orders")
public class KitchenOrdersServlet extends HttpServlet {

    private static final DateTimeFormatter ORDER_TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @Inject
    private OrderBean orderBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<OrderDto> orders = orderBean.findActiveOrders();
        Map<Long, String> formattedDates = new HashMap<>();
        for (OrderDto order : orders) {
            String formatted = order.getOrderDate() != null
                    ? order.getOrderDate().format(ORDER_TIME_FORMAT)
                    : "";
            formattedDates.put(order.getId(), formatted);
        }

        HttpSession session = request.getSession(false);
        if (session != null) {
            Object message = session.getAttribute("kitchenMessage");
            if (message != null) {
                request.setAttribute("kitchenMessage", message);
                session.removeAttribute("kitchenMessage");
            }
            Object error = session.getAttribute("kitchenError");
            if (error != null) {
                request.setAttribute("kitchenError", error);
                session.removeAttribute("kitchenError");
            }
        }

        request.setAttribute("activePage", "Kitchen");
        request.setAttribute("orders", orders);
        request.setAttribute("formattedDates", formattedDates);

        request.getRequestDispatcher("/WEB-INF/pages/kitchen/orders.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String orderIdParam = request.getParameter("orderId");
        String newStatus = request.getParameter("newStatus");
        HttpSession session = request.getSession(true);

        if (orderIdParam != null && !orderIdParam.isBlank() && newStatus != null && !newStatus.isBlank()) {
            try {
                Long orderId = Long.parseLong(orderIdParam.trim());
                orderBean.updateOrderStatus(orderId, newStatus.trim());
                session.setAttribute("kitchenMessage", "Order #" + orderId + " status updated to " + newStatus.trim() + ".");
            } catch (Exception e) {
                Throwable cause = e.getCause() != null ? e.getCause() : e;
                session.setAttribute("kitchenError", cause.getMessage() != null ? cause.getMessage() : "Could not update order status.");
            }
        }

        response.sendRedirect(request.getContextPath() + "/kitchen/Orders");
    }
}
