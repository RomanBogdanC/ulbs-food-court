package com.ulbs.foodcourt.ejb;

import com.ulbs.foodcourt.common.CartItemDto;
import com.ulbs.foodcourt.common.MenuItemDto;
import jakarta.ejb.Stateful;
import jakarta.enterprise.context.SessionScoped;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Stateful
@SessionScoped
public class CartBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Map<Long, CartItemDto> items = new LinkedHashMap<>();

    public void addItem(MenuItemDto item, int quantity) {
        if (item == null || item.getId() == null || quantity <= 0) {
            return;
        }

        CartItemDto existing = items.get(item.getId());
        int newQuantity = existing != null ? existing.getQuantity() + quantity : quantity;
        items.put(item.getId(), new CartItemDto(
                item.getId(),
                item.getName(),
                item.getPrice(),
                newQuantity
        ));
    }

    public void updateQuantity(Long menuItemId, int quantity) {
        if (menuItemId == null || !items.containsKey(menuItemId)) {
            return;
        }

        if (quantity <= 0) {
            items.remove(menuItemId);
            return;
        }

        CartItemDto existing = items.get(menuItemId);
        items.put(menuItemId, new CartItemDto(
                existing.getMenuItemId(),
                existing.getName(),
                existing.getUnitPrice(),
                quantity
        ));
    }

    public void removeItem(Long menuItemId) {
        if (menuItemId != null) {
            items.remove(menuItemId);
        }
    }

    public void clearCart() {
        items.clear();
    }

    public List<CartItemDto> getItems() {
        return new ArrayList<>(items.values());
    }

    public Double getSubtotal() {
        double subtotal = 0.0;
        for (CartItemDto item : items.values()) {
            subtotal += item.getLineTotal();
        }
        return Math.round(subtotal * 100.0) / 100.0;
    }
}
