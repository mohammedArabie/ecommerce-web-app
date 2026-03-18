package com.store.ecommerce.dto;

import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * DTO for {@link com.store.ecommerce.entity.OrderItem}
 */
public class OrderItemDto implements Serializable {
    private final Integer id;

    private final ProductDTO product;
    @NotNull
    private final Integer quantity;
    @NotNull
    private final BigDecimal priceAtPurchase;

    public OrderItemDto(Integer id, ProductDTO product, Integer quantity, BigDecimal priceAtPurchase) {
        this.id = id;
        this.product = product;
        this.quantity = quantity;
        this.priceAtPurchase = priceAtPurchase;
    }

    public Integer getId() {
        return id;
    }


    public ProductDTO getProduct() {
        return product;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public BigDecimal getPriceAtPurchase() {
        return priceAtPurchase;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderItemDto entity = (OrderItemDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.product, entity.product) &&
                Objects.equals(this.quantity, entity.quantity) &&
                Objects.equals(this.priceAtPurchase, entity.priceAtPurchase);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, product, quantity, priceAtPurchase);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "product = " + product + ", " +
                "quantity = " + quantity + ", " +
                "priceAtPurchase = " + priceAtPurchase + ")";
    }
}