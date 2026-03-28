package com.store.ecommerce.service;

import com.store.ecommerce.dto.CartSummary;

import java.util.Map;

public interface CartService {
    CartSummary getCartSummary(Integer userId);

    void addItem(Integer userId, Integer productId);

    void increaseQuantity(Integer userId, Integer productId);

    void decreaseQuantity(Integer userId, Integer productId);

    void removeItem(Integer userId, Integer productId);

    void clearCart(Integer userId);

    CartSummary syncAndGetSessionCartSummary(Map<Integer, Integer> sessionCart);

    void replaceUserCartWithSession(Integer userId, Map<Integer, Integer> sessionCart);

    void addSessionItem(Map<Integer, Integer> sessionCart, Integer productId);

    void increaseSessionQuantity(Map<Integer, Integer> sessionCart, Integer productId);

    void decreaseSessionQuantity(Map<Integer, Integer> sessionCart, Integer productId);

    int getCartCount(Integer userId);
}