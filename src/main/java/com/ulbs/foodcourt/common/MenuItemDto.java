package com.ulbs.foodcourt.common;

import java.io.Serializable;

public class MenuItemDto implements Serializable {

    private final Long id;
    private final String name;
    private final String description;
    private final Double price;
    private final Integer stock;
    private final String imageUrl;
    private final Long categoryId;
    private final String categoryName;

    public MenuItemDto(Long id, String name, String description, Double price, Integer stock,
                       String imageUrl, Long categoryId, String categoryName) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.imageUrl = imageUrl;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Double getPrice() {
        return price;
    }

    public Integer getStock() {
        return stock;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }
}
