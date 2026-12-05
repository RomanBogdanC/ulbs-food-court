package com.ulbs.foodcourt.ejb;

import com.ulbs.foodcourt.common.CartItemDto;
import com.ulbs.foodcourt.common.OrderDto;
import com.ulbs.foodcourt.common.OrderItemDto;
import com.ulbs.foodcourt.entities.MenuItem;
import com.ulbs.foodcourt.entities.Order;
import com.ulbs.foodcourt.entities.OrderItem;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Stateless
public class OrderBean {

    private static final List<String> VALID_STATUSES = Arrays.asList("NEW", "PREPARING", "READY", "PICKED_UP");

    @PersistenceContext
    private EntityManager entityManager;

    @Inject
    private DiscountBean discountBean;

    public OrderDto placeOrder(List<CartItemDto> items, String badgeCode) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item.");
        }

        Order order = new Order();
        double subtotal = 0.0;

        for (CartItemDto cartItem : items) {
            if (cartItem == null || cartItem.getMenuItemId() == null
                    || cartItem.getQuantity() == null || cartItem.getQuantity() <= 0) {
                throw new IllegalArgumentException("Invalid cart item or quantity.");
            }

            MenuItem menuItem = entityManager.find(MenuItem.class, cartItem.getMenuItemId());
            if (menuItem == null) {
                throw new IllegalArgumentException("Menu item not found: " + cartItem.getMenuItemId());
            }

            if (menuItem.getStock() < cartItem.getQuantity()) {
                throw new IllegalStateException("Insufficient stock for item: " + menuItem.getName());
            }

            menuItem.setStock(menuItem.getStock() - cartItem.getQuantity());

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setMenuItem(menuItem);
            orderItem.setItemName(menuItem.getName());
            orderItem.setUnitPrice(menuItem.getPrice());
            orderItem.setQuantity(cartItem.getQuantity());
            order.getOrderItems().add(orderItem);

            subtotal += menuItem.getPrice() * cartItem.getQuantity();
        }

        subtotal = roundTwoDecimals(subtotal);

        String normalizedBadge = (badgeCode != null && !badgeCode.isBlank()) ? badgeCode.trim() : null;
        double discountAmount = normalizedBadge != null
                ? discountBean.calculateDiscountForBadge(subtotal, normalizedBadge)
                : 0.0;
        double finalTotal = roundTwoDecimals(subtotal - discountAmount);

        order.setOrderDate(LocalDateTime.now());
        order.setSubtotal(subtotal);
        order.setDiscountAmount(discountAmount);
        order.setFinalTotal(finalTotal);
        order.setBadgeCode(normalizedBadge);
        order.setStatus("NEW");

        entityManager.persist(order);
        entityManager.flush();

        return toOrderDto(order);
    }

    public OrderDto findOrderById(Long id) {
        if (id == null) {
            return null;
        }

        Order order = entityManager.find(Order.class, id);
        return order != null ? toOrderDto(order) : null;
    }

    public List<OrderDto> findActiveOrders() {
        List<Order> orders = entityManager.createQuery(
                        "SELECT o FROM Order o WHERE o.status <> :pickedUp ORDER BY o.orderDate ASC",
                        Order.class)
                .setParameter("pickedUp", "PICKED_UP")
                .getResultList();

        return copyOrdersToDto(orders);
    }

    public void updateOrderStatus(Long orderId, String newStatus) {
        if (orderId == null) {
            throw new IllegalArgumentException("Order ID cannot be null.");
        }
        if (newStatus == null || !VALID_STATUSES.contains(newStatus)) {
            throw new IllegalArgumentException("Invalid order status: " + newStatus);
        }

        Order order = entityManager.find(Order.class, orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order not found: " + orderId);
        }

        order.setStatus(newStatus);
    }

    public List<OrderDto> findOrdersPaginated(LocalDate filterDate, String sortDirection, int page, int pageSize) {
        int safePage = Math.max(page, 1);
        int safePageSize = pageSize > 0 ? pageSize : 10;
        String direction = "ASC".equalsIgnoreCase(sortDirection) ? "ASC" : "DESC";

        TypedQuery<Order> query;
        if (filterDate != null) {
            LocalDateTime start = filterDate.atStartOfDay();
            LocalDateTime end = filterDate.plusDays(1).atStartOfDay();
            query = entityManager.createQuery(
                            "SELECT o FROM Order o WHERE o.orderDate >= :start AND o.orderDate < :end ORDER BY o.orderDate " + direction,
                            Order.class)
                    .setParameter("start", start)
                    .setParameter("end", end);
        } else {
            query = entityManager.createQuery(
                    "SELECT o FROM Order o ORDER BY o.orderDate " + direction,
                    Order.class);
        }

        query.setFirstResult((safePage - 1) * safePageSize);
        query.setMaxResults(safePageSize);

        return copyOrdersToDto(query.getResultList());
    }

    public long countOrders(LocalDate filterDate) {
        Long count;
        if (filterDate != null) {
            LocalDateTime start = filterDate.atStartOfDay();
            LocalDateTime end = filterDate.plusDays(1).atStartOfDay();
            count = entityManager.createQuery(
                            "SELECT COUNT(o) FROM Order o WHERE o.orderDate >= :start AND o.orderDate < :end",
                            Long.class)
                    .setParameter("start", start)
                    .setParameter("end", end)
                    .getSingleResult();
        } else {
            count = entityManager.createQuery("SELECT COUNT(o) FROM Order o", Long.class)
                    .getSingleResult();
        }
        return count != null ? count : 0L;
    }

    private List<OrderDto> copyOrdersToDto(List<Order> orders) {
        List<OrderDto> result = new ArrayList<>();
        for (Order order : orders) {
            result.add(toOrderDto(order));
        }
        return result;
    }

    private OrderDto toOrderDto(Order order) {
        List<OrderItemDto> itemDtos = new ArrayList<>();
        for (OrderItem item : order.getOrderItems()) {
            Long menuItemId = item.getMenuItem() != null ? item.getMenuItem().getId() : null;
            itemDtos.add(new OrderItemDto(
                    item.getId(),
                    menuItemId,
                    item.getItemName(),
                    item.getUnitPrice(),
                    item.getQuantity()
            ));
        }

        return new OrderDto(
                order.getId(),
                order.getOrderDate(),
                order.getSubtotal(),
                order.getDiscountAmount(),
                order.getFinalTotal(),
                order.getBadgeCode(),
                order.getStatus(),
                itemDtos
        );
    }

    private double roundTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
