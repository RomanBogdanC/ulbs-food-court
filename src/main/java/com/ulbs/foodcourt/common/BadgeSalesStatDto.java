package com.ulbs.foodcourt.common;

import java.io.Serializable;

public class BadgeSalesStatDto implements Serializable {

    private final String badgeCode;
    private final Long orderCount;
    private final Double totalSpent;

    public BadgeSalesStatDto(String badgeCode, Long orderCount, Double totalSpent) {
        this.badgeCode = badgeCode;
        this.orderCount = orderCount;
        this.totalSpent = totalSpent;
    }

    public String getBadgeCode() {
        return badgeCode;
    }

    public Long getOrderCount() {
        return orderCount;
    }

    public Double getTotalSpent() {
        return totalSpent;
    }
}
