package com.store.ecommerce.dto;

import java.util.List;

public class CartSummary {
    private final List<CartItemDto> items;
    private final int itemCount;
    private final double subtotal;
    private final double shipping;
    private final double tax;
    private final double total;

    public CartSummary(List<CartItemDto> items,
                       int itemCount,
                       double subtotal,
                       double shipping,
                       double tax,
                       double total) {
        this.items = items;
        this.itemCount = itemCount;
        this.subtotal = subtotal;
        this.shipping = shipping;
        this.tax = tax;
        this.total = total;
    }

    public List<CartItemDto> getItems() {
        return items;
    }

    public int getItemCount() {
        return itemCount;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getShipping() {
        return shipping;
    }

    public double getTax() {
        return tax;
    }

    public double getTotal() {
        return total;
    }
}
