package com.store.ecommerce.dto;

import java.math.BigDecimal;

public class CartItemDto {
    private final int productId;
    private final String name;
    private final String category;
    private final BigDecimal price;
    private final int quantity;
    private final String imageUrl;

    public CartItemDto(int productId, String name, String category,
                       BigDecimal price, int quantity, String imageUrl) {
        this.productId = productId;
        this.name = name;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
        this.imageUrl = imageUrl;
    }

    public int getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public BigDecimal getLineTotal() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }
}