package com.ulbs.foodcourt.servlets.customer;

import com.ulbs.foodcourt.common.AcademicMemberDto;
import com.ulbs.foodcourt.common.CartItemDto;
import com.ulbs.foodcourt.common.OrderDto;
import com.ulbs.foodcourt.ejb.CartBean;
import com.ulbs.foodcourt.ejb.DiscountBean;
import com.ulbs.foodcourt.ejb.OrderBean;
import jakarta.ejb.EJBException;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "CheckoutServlet", value = "/Checkout")
public class CheckoutServlet extends HttpServlet {

    @Inject
    private CartBean cartBean;

    @Inject
    private DiscountBean discountBean;

    @Inject
    private OrderBean orderBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        List<CartItemDto> cartItems = cartBean.getItems();

        if (cartItems.isEmpty()) {
            session.setAttribute("cartWarning", "Your cart is empty.");
            response.sendRedirect(request.getContextPath() + "/Cart");
            return;
        }

        double subtotal = cartBean.getSubtotal();
        String appliedBadgeCode = (String) session.getAttribute("appliedBadgeCode");
        AcademicMemberDto academicMember = null;
        double discountAmount = 0.0;

        if (appliedBadgeCode != null && !appliedBadgeCode.isBlank()) {
            academicMember = discountBean.findMemberByBadgeCode(appliedBadgeCode);
            if (academicMember != null) {
                discountAmount = discountBean.computeDiscountAmount(subtotal, academicMember.getMemberType());
            } else {
                session.removeAttribute("appliedBadgeCode");
                appliedBadgeCode = null;
            }
        }

        double finalTotal = Math.round((subtotal - discountAmount) * 100.0) / 100.0;

        request.setAttribute("activePage", "Cart");
        request.setAttribute("cartItems", cartItems);
        request.setAttribute("subtotal", subtotal);
        request.setAttribute("discountAmount", discountAmount);
        request.setAttribute("finalTotal", finalTotal);
        request.setAttribute("appliedBadgeCode", appliedBadgeCode);
        request.setAttribute("academicMember", academicMember);

        request.getRequestDispatcher("/WEB-INF/pages/customer/checkout.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession();
        List<CartItemDto> cartItems = cartBean.getItems();

        if (cartItems.isEmpty()) {
            session.setAttribute("cartWarning", "Your cart is empty.");
            response.sendRedirect(request.getContextPath() + "/Cart");
            return;
        }

        String appliedBadgeCode = (String) session.getAttribute("appliedBadgeCode");

        try {
            OrderDto order = orderBean.placeOrder(cartItems, appliedBadgeCode);
            cartBean.clearCart();
            session.removeAttribute("appliedBadgeCode");
            session.setAttribute("cartCount", 0);

            response.sendRedirect(request.getContextPath() + "/Receipt?orderId=" + order.getId());
        } catch (EJBException e) {
            String message = e.getCausedByException() != null && e.getCausedByException().getMessage() != null
                    ? e.getCausedByException().getMessage()
                    : "Unable to place order. Please review your cart.";
            session.setAttribute("cartWarning", message);
            response.sendRedirect(request.getContextPath() + "/Cart");
        } catch (IllegalArgumentException | IllegalStateException e) {
            session.setAttribute("cartWarning", e.getMessage());
            response.sendRedirect(request.getContextPath() + "/Cart");
        }
    }
}
