package com.ulbs.foodcourt.ejb;

import com.ulbs.foodcourt.common.CategoryDto;
import com.ulbs.foodcourt.common.MenuItemDto;
import de.hilling.junit.cdi.CdiTestJunitExtension;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

@ExtendWith(CdiTestJunitExtension.class)
class MenuBeanTest {

    @Inject
    private MenuBean menuBean;

    @Inject
    private EntityManager entityManager;

    @BeforeEach
    void cleanDatabase() {
        entityManager.createQuery("DELETE FROM OrderItem").executeUpdate();
        entityManager.createQuery("DELETE FROM Order").executeUpdate();
        entityManager.createQuery("DELETE FROM MenuItem").executeUpdate();
        entityManager.createQuery("DELETE FROM Category").executeUpdate();
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void createCategory_savesAndListsCategoriesAlphabetically() {
        // Act
        menuBean.createCategory("Drinks");
        menuBean.createCategory("Burgers");
        List<CategoryDto> categories = menuBean.findAllCategories();

        // Assert
        assertEquals(2, categories.size());
        assertEquals("Burgers", categories.get(0).getName());
        assertEquals("Drinks", categories.get(1).getName());
    }

    @Test
    void createAndUpdateItem_persistsChanges() {
        // Arrange
        CategoryDto burgers = menuBean.createCategory("Burgers");
        CategoryDto specials = menuBean.createCategory("Specials");
        MenuItemDto created = menuBean.createItem(
                "Cheese Burger", "Classic beef", 24.50, 15, "burger.jpg", burgers.getId()
        );

        // Act
        menuBean.updateItem(
                created.getId(), "Double Cheese Burger", "Double beef", 31.00, 10, "double.jpg", specials.getId()
        );
        entityManager.flush();
        MenuItemDto updated = menuBean.findItemById(created.getId());

        // Assert
        assertNotNull(updated);
        assertEquals("Double Cheese Burger", updated.getName());
        assertEquals(31.00, updated.getPrice());
        assertEquals(10, updated.getStock());
        assertEquals("Specials", updated.getCategoryName());
    }

    @Test
    void findItemsByCategory_returnsOnlyMatchingCategoryItems() {
        // Arrange
        CategoryDto burgers = menuBean.createCategory("Burgers");
        CategoryDto drinks = menuBean.createCategory("Drinks");
        menuBean.createItem("Classic Burger", "Beef", 25.00, 10, null, burgers.getId());
        menuBean.createItem("Veggie Burger", "Plant-based", 22.00, 8, null, burgers.getId());
        menuBean.createItem("Lemonade", "Fresh citrus", 10.00, 20, null, drinks.getId());

        // Act
        List<MenuItemDto> burgerItems = menuBean.findItemsByCategory(burgers.getId());

        // Assert
        assertEquals(2, burgerItems.size());
        assertEquals("Classic Burger", burgerItems.get(0).getName());
        assertEquals("Veggie Burger", burgerItems.get(1).getName());
    }

    @Test
    void deleteItemsByIds_removesSelectedItem() {
        // Arrange
        CategoryDto drinks = menuBean.createCategory("Drinks");
        MenuItemDto lemonade = menuBean.createItem("Lemonade", "Fresh", 10.00, 20, null, drinks.getId());
        MenuItemDto water = menuBean.createItem("Still Water", "500ml", 6.00, 30, null, drinks.getId());

        // Act
        menuBean.deleteItemsByIds(Collections.singletonList(lemonade.getId()));
        entityManager.flush();

        // Assert
        assertNull(menuBean.findItemById(lemonade.getId()));
        assertNotNull(menuBean.findItemById(water.getId()));
    }
}
