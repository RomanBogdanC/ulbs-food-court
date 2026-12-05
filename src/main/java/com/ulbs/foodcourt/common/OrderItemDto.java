package com.ulbs.foodcourt.common;

import java.io.Serializable;

public class OrderItemDto implements Serializable {

    private final Long id;
    private final Long menuItemId;
    private final String itemName;
    private final Double unitPrice;
    private final Integer quantity;

    public OrderItemDto(Long id, Long menuItemId, String itemName, Double unitPrice, Integer quantity) {
        this.id = id;
        this.menuItemId = menuItemId;
        this.itemName = itemName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public Long getId() {
        return id;
    }

    public Long getMenuItemId() {
        return menuItemId;
    }

    public String getItemName() {
        return itemName;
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
