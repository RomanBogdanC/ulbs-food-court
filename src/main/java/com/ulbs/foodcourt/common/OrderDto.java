package com.ulbs.foodcourt.common;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

public class OrderDto implements Serializable {

    private final Long id;
    private final LocalDateTime orderDate;
    private final Double subtotal;
    private final Double discountAmount;
    private final Double finalTotal;
    private final String badgeCode;
    private final String status;
    private final List<OrderItemDto> items;

    public OrderDto(Long id, LocalDateTime orderDate, Double subtotal, Double discountAmount,
                    Double finalTotal, String badgeCode, String status, List<OrderItemDto> items) {
        this.id = id;
        this.orderDate = orderDate;
        this.subtotal = subtotal;
        this.discountAmount = discountAmount;
        this.finalTotal = finalTotal;
        this.badgeCode = badgeCode;
        this.status = status;
        this.items = items;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public Double getSubtotal() {
        return subtotal;
    }

    public Double getDiscountAmount() {
        return discountAmount;
    }

    public Double getFinalTotal() {
        return finalTotal;
    }

    public String getBadgeCode() {
        return badgeCode;
    }

    public String getStatus() {
        return status;
    }

    public List<OrderItemDto> getItems() {
        return items;
    }
}
