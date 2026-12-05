package com.ulbs.foodcourt.servlets.customer;

import com.ulbs.foodcourt.common.OrderDto;
import com.ulbs.foodcourt.ejb.OrderBean;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.format.DateTimeFormatter;

@WebServlet(name = "ReceiptServlet", value = "/Receipt")
public class ReceiptServlet extends HttpServlet {

    private static final DateTimeFormatter RECEIPT_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @Inject
    private OrderBean orderBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String orderIdParam = request.getParameter("orderId");
        if (orderIdParam == null || orderIdParam.isBlank()) {
            response.sendRedirect(request.getContextPath() + "/Menu");
            return;
        }

        Long orderId;
        try {
            orderId = Long.parseLong(orderIdParam.trim());
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/Menu");
            return;
        }

        OrderDto order = orderBean.findOrderById(orderId);
        if (order == null) {
            response.sendRedirect(request.getContextPath() + "/Menu");
            return;
        }

        String formattedOrderDate = order.getOrderDate() != null
                ? order.getOrderDate().format(RECEIPT_DATE_FORMAT)
                : "";

        request.setAttribute("activePage", "Menu");
        request.setAttribute("order", order);
        request.setAttribute("formattedOrderDate", formattedOrderDate);

        request.getRequestDispatcher("/WEB-INF/pages/customer/receipt.jsp").forward(request, response);
    }
}
