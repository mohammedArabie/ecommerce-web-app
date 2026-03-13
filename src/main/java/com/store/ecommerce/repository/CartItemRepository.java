package com.store.ecommerce.repository;

import com.store.ecommerce.entity.CartItem;
import com.store.ecommerce.entity.CartItemId;

import java.util.List;

public interface CartItemRepository extends Repository<CartItem, CartItemId> {
    List<CartItem> findByUserId(Integer userId);

    void clearCartByUserId(Integer userId);
}
