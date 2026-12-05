package com.ulbs.foodcourt.servlets.customer;

import com.ulbs.foodcourt.common.AcademicMemberDto;
import com.ulbs.foodcourt.common.CartItemDto;
import com.ulbs.foodcourt.common.MenuItemDto;
import com.ulbs.foodcourt.ejb.CartBean;
import com.ulbs.foodcourt.ejb.DiscountBean;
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

@WebServlet(name = "CartServlet", value = "/Cart")
public class CartServlet extends HttpServlet {

    @Inject
    private CartBean cartBean;

    @Inject
    private MenuBean menuBean;

    @Inject
    private DiscountBean discountBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        List<CartItemDto> cartItems = cartBean.getItems();
        double subtotal = cartBean.getSubtotal();
        session.setAttribute("cartCount", countCartItems(cartItems));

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

        Object cartMessage = session.getAttribute("cartMessage");
        if (cartMessage != null) {
            request.setAttribute("cartMessage", cartMessage);
            session.removeAttribute("cartMessage");
        }

        Object cartWarning = session.getAttribute("cartWarning");
        if (cartWarning != null) {
            request.setAttribute("cartWarning", cartWarning);
            session.removeAttribute("cartWarning");
        }

        request.setAttribute("activePage", "Cart");
        request.setAttribute("cartItems", cartItems);
        request.setAttribute("subtotal", subtotal);
        request.setAttribute("discountAmount", discountAmount);
        request.setAttribute("finalTotal", finalTotal);
        request.setAttribute("appliedBadgeCode", appliedBadgeCode);
        request.setAttribute("academicMember", academicMember);

        request.getRequestDispatcher("/WEB-INF/pages/customer/cart.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession();
        String action = request.getParameter("action");

        if ("add".equals(action)) {
            handleAdd(request, session);
            String categoryId = request.getParameter("categoryId");
            String redirectUrl = request.getContextPath() + "/Menu";
            if (categoryId != null && !categoryId.isBlank()) {
                redirectUrl += "?categoryId=" + categoryId.trim();
            }
            response.sendRedirect(redirectUrl);
            return;
        }

        if ("update".equals(action)) {
            handleUpdate(request, session);
        } else if ("remove".equals(action)) {
            handleRemove(request, session);
        } else if ("applyBadge".equals(action)) {
            handleApplyBadge(request, session);
        }

        response.sendRedirect(request.getContextPath() + "/Cart");
    }

    private void handleAdd(HttpServletRequest request, HttpSession session) {
        Long itemId = parseLong(request.getParameter("itemId"));
        int quantity = parseInt(request.getParameter("quantity"), 1);

        if (itemId == null || quantity <= 0) {
            return;
        }

        MenuItemDto item = menuBean.findItemById(itemId);
        if (item == null || item.getStock() == null || item.getStock() <= 0) {
            session.setAttribute("menuWarning", "This item is currently out of stock.");
            return;
        }

        int existingQty = findCurrentQuantity(itemId);
        if (existingQty + quantity > item.getStock()) {
            session.setAttribute("menuWarning",
                    "Cannot add more than available stock (" + item.getStock() + ") for " + item.getName() + ".");
            return;
        }

        cartBean.addItem(item, quantity);
        session.setAttribute("cartCount", countCartItems(cartBean.getItems()));
        session.setAttribute("menuMessage", "Added " + quantity + " x " + item.getName() + " to your cart.");
    }

    private void handleUpdate(HttpServletRequest request, HttpSession session) {
        Long itemId = parseLong(request.getParameter("itemId"));
        int quantity = parseInt(request.getParameter("quantity"), 0);

        if (itemId == null) {
            return;
        }

        if (quantity <= 0) {
            cartBean.removeItem(itemId);
        } else {
            MenuItemDto item = menuBean.findItemById(itemId);
            if (item != null && item.getStock() != null && quantity > item.getStock()) {
                cartBean.updateQuantity(itemId, item.getStock());
                session.setAttribute("cartWarning",
                        "Only " + item.getStock() + " left in stock for " + item.getName() + ".");
            } else {
                cartBean.updateQuantity(itemId, quantity);
            }
        }

        session.setAttribute("cartCount", countCartItems(cartBean.getItems()));
    }

    private void handleRemove(HttpServletRequest request, HttpSession session) {
        Long itemId = parseLong(request.getParameter("itemId"));
        if (itemId != null) {
            cartBean.removeItem(itemId);
            session.setAttribute("cartCount", countCartItems(cartBean.getItems()));
        }
    }

    private void handleApplyBadge(HttpServletRequest request, HttpSession session) {
        String badgeCode = request.getParameter("badgeCode");
        if (badgeCode == null || badgeCode.isBlank()) {
            session.removeAttribute("appliedBadgeCode");
            session.setAttribute("cartWarning", "ID invalid - 0% discount applied");
            return;
        }

        AcademicMemberDto member = discountBean.findMemberByBadgeCode(badgeCode.trim());
        if (member == null) {
            session.removeAttribute("appliedBadgeCode");
            session.setAttribute("cartWarning", "ID invalid - 0% discount applied");
            return;
        }

        session.setAttribute("appliedBadgeCode", member.getBadgeCode());
        int discountPercent = "PROFESSOR".equalsIgnoreCase(member.getMemberType()) ? 15 : 10;
        session.setAttribute("cartMessage",
                "Badge " + member.getBadgeCode() + " applied (" + member.getFullName() + " - "
                        + discountPercent + "% discount).");
    }

    private int findCurrentQuantity(Long itemId) {
        for (CartItemDto cartItem : cartBean.getItems()) {
            if (itemId.equals(cartItem.getMenuItemId())) {
                return cartItem.getQuantity();
            }
        }
        return 0;
    }

    private int countCartItems(List<CartItemDto> items) {
        int total = 0;
        for (CartItemDto item : items) {
            total += item.getQuantity();
        }
        return total;
    }

    private Long parseLong(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private int parseInt(String value, int defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
