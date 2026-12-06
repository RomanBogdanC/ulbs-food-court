package com.ulbs.foodcourt.ejb;

import com.ulbs.foodcourt.common.CartItemDto;
import com.ulbs.foodcourt.common.MenuItemDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CartBeanTest {

    private CartBean cartBean;
    private MenuItemDto burger;
    private MenuItemDto lemonade;

    @BeforeEach
    void setUp() {
        cartBean = new CartBean();
        burger = new MenuItemDto(1L, "Classic Burger", "Beef burger", 25.50, 10, null, 1L, "Burgers");
        lemonade = new MenuItemDto(2L, "Lemonade", "Fresh citrus", 12.00, 20, null, 2L, "Drinks");
    }

    @Test
    void addItem_addsNewItemAndAccumulatesQuantity() {
        // Act
        cartBean.addItem(burger, 1);
        cartBean.addItem(burger, 2);

        // Assert
        List<CartItemDto> items = cartBean.getItems();
        assertEquals(1, items.size());
        assertEquals(3, items.get(0).getQuantity());
    }

    @Test
    void updateQuantity_updatesAmountAndRemovesWhenZero() {
        // Arrange
        cartBean.addItem(burger, 1);

        // Act
        cartBean.updateQuantity(burger.getId(), 4);

        // Assert
        assertEquals(4, cartBean.getItems().get(0).getQuantity());

        // Act
        cartBean.updateQuantity(burger.getId(), 0);

        // Assert
        assertTrue(cartBean.getItems().isEmpty());
    }

    @Test
    void removeItem_removesSelectedItem() {
        // Arrange
        cartBean.addItem(burger, 1);
        cartBean.addItem(lemonade, 2);

        // Act
        cartBean.removeItem(burger.getId());

        // Assert
        List<CartItemDto> items = cartBean.getItems();
        assertEquals(1, items.size());
        assertEquals(lemonade.getId(), items.get(0).getMenuItemId());
    }

    @Test
    void getSubtotal_calculatesTotalForAllItems() {
        // Arrange
        cartBean.addItem(burger, 2);    // 51.00
        cartBean.addItem(lemonade, 3);  // 36.00

        // Act
        Double subtotal = cartBean.getSubtotal();

        // Assert
        assertEquals(87.00, subtotal);
    }

    @Test
    void clearCart_emptiesCartAndResetsSubtotal() {
        // Arrange
        cartBean.addItem(burger, 2);
        cartBean.addItem(lemonade, 1);

        // Act
        cartBean.clearCart();

        // Assert
        assertTrue(cartBean.getItems().isEmpty());
        assertEquals(0.0, cartBean.getSubtotal());
    }
}
