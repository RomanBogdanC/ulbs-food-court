package com.ulbs.foodcourt.common;

import java.io.Serializable;

public class CartItemDto implements Serializable {

    private final Long menuItemId;
    private final String name;
    private final Double unitPrice;
    private final Integer quantity;

    public CartItemDto(Long menuItemId, String name, Double unitPrice, Integer quantity) {
        this.menuItemId = menuItemId;
        this.name = name;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public Long getMenuItemId() {
        return menuItemId;
    }

    public String getName() {
        return name;
    }

    public Double getUnitPrice() {
        return unitPrice;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public Double getLineTotal() {
        return unitPrice * quantity;
    }
}
