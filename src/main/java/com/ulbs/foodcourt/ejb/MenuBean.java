package com.ulbs.foodcourt.ejb;

import com.ulbs.foodcourt.common.CategoryDto;
import com.ulbs.foodcourt.common.MenuItemDto;
import com.ulbs.foodcourt.entities.Category;
import com.ulbs.foodcourt.entities.MenuItem;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Stateless
public class MenuBean {

    @PersistenceContext
    private EntityManager entityManager;

    public List<CategoryDto> findAllCategories() {
        List<Category> categories = entityManager.createQuery(
                        "SELECT c FROM Category c ORDER BY c.name ASC", Category.class)
                .getResultList();

        List<CategoryDto> result = new ArrayList<>();
        for (Category category : categories) {
            result.add(new CategoryDto(category.getId(), category.getName()));
        }
        return result;
    }

    public CategoryDto createCategory(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Category name cannot be empty.");
        }

        Category category = new Category();
        category.setName(name.trim());
        entityManager.persist(category);
        entityManager.flush();

        return new CategoryDto(category.getId(), category.getName());
    }

    public void deleteCategory(Long id) {
        if (id == null) {
            return;
        }

        Category category = entityManager.find(Category.class, id);
        if (category == null) {
            return;
        }

        Long itemCount = entityManager.createQuery(
                        "SELECT COUNT(m) FROM MenuItem m WHERE m.category.id = :categoryId", Long.class)
                .setParameter("categoryId", id)
                .getSingleResult();

        if (itemCount > 0) {
            throw new IllegalStateException("Cannot delete a category that still has menu items.");
        }

        entityManager.remove(category);
    }

    public List<MenuItemDto> findAllItems() {
        List<MenuItem> items = entityManager.createQuery(
                        "SELECT m FROM MenuItem m ORDER BY m.category.name ASC, m.name ASC", MenuItem.class)
                .getResultList();

        return copyItemsToDto(items);
    }

    public List<MenuItemDto> findItemsByCategory(Long categoryId) {
        if (categoryId == null) {
            return new ArrayList<>();
        }

        List<MenuItem> items = entityManager.createQuery(
                        "SELECT m FROM MenuItem m WHERE m.category.id = :categoryId ORDER BY m.name ASC",
                        MenuItem.class)
                .setParameter("categoryId", categoryId)
                .getResultList();

        return copyItemsToDto(items);
    }

    public MenuItemDto findItemById(Long id) {
        if (id == null) {
            return null;
        }

        MenuItem item = entityManager.find(MenuItem.class, id);
        return item != null ? toMenuItemDto(item) : null;
    }

    public MenuItemDto createItem(String name, String description, Double price, Integer stock,
                                  String imageUrl, Long categoryId) {
        Category category = entityManager.find(Category.class, categoryId);
        if (category == null) {
            throw new IllegalArgumentException("Category not found: " + categoryId);
        }

        MenuItem item = new MenuItem();
        item.setName(name);
        item.setDescription(description);
        item.setPrice(price);
        item.setStock(stock);
        item.setImageUrl(imageUrl);
        item.setCategory(category);

        entityManager.persist(item);
        entityManager.flush();

        return toMenuItemDto(item);
    }

    public void updateItem(Long id, String name, String description, Double price, Integer stock,
                           String imageUrl, Long categoryId) {
        MenuItem item = entityManager.find(MenuItem.class, id);
        if (item == null) {
            throw new IllegalArgumentException("Menu item not found: " + id);
        }

        Category category = entityManager.find(Category.class, categoryId);
        if (category == null) {
            throw new IllegalArgumentException("Category not found: " + categoryId);
        }

        item.setName(name);
        item.setDescription(description);
        item.setPrice(price);
        item.setStock(stock);
        item.setImageUrl(imageUrl);
        item.setCategory(category);
    }

    public void deleteItemsByIds(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }

        for (Long id : ids) {
            if (id == null) {
                continue;
            }
            MenuItem item = entityManager.find(MenuItem.class, id);
            if (item != null) {
                entityManager.createQuery(
                                "UPDATE OrderItem oi SET oi.menuItem = NULL WHERE oi.menuItem.id = :itemId")
                        .setParameter("itemId", id)
                        .executeUpdate();
                entityManager.remove(item);
            }
        }
    }

    private List<MenuItemDto> copyItemsToDto(List<MenuItem> items) {
        List<MenuItemDto> result = new ArrayList<>();
        for (MenuItem item : items) {
            result.add(toMenuItemDto(item));
        }
        return result;
    }

    private MenuItemDto toMenuItemDto(MenuItem item) {
        Long categoryId = item.getCategory() != null ? item.getCategory().getId() : null;
        String categoryName = item.getCategory() != null ? item.getCategory().getName() : null;
        return new MenuItemDto(
                item.getId(),
                item.getName(),
                item.getDescription(),
                item.getPrice(),
                item.getStock(),
                item.getImageUrl(),
                categoryId,
                categoryName
        );
    }
}
