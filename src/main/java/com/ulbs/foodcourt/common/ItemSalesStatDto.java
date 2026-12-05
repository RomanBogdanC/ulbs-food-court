package com.ulbs.foodcourt.common;

import java.io.Serializable;

public class ItemSalesStatDto implements Serializable {

    private final String itemName;
    private final Long totalQuantity;
    private final Double totalRevenue;

    public ItemSalesStatDto(String itemName, Long totalQuantity, Double totalRevenue) {
        this.itemName = itemName;
        this.totalQuantity = totalQuantity;
        this.totalRevenue = totalRevenue;
    }

    public String getItemName() {
        return itemName;
    }

    public Long getTotalQuantity() {
        return totalQuantity;
    }

    public Double getTotalRevenue() {
        return totalRevenue;
    }
}
