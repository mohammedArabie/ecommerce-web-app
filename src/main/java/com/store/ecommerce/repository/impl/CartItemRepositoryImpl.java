package com.store.ecommerce.repository.impl;

import com.store.ecommerce.entity.CartItem;
import com.store.ecommerce.entity.CartItemId;
import com.store.ecommerce.persistence.EntityManagerContext;
import com.store.ecommerce.repository.CartItemRepository;

import java.util.List;

public class CartItemRepositoryImpl extends JpaRepository<CartItem, CartItemId>
        implements CartItemRepository {
    public CartItemRepositoryImpl(EntityManagerContext entityManagerContext) {
        super(entityManagerContext, CartItem.class);
    }

    @Override
    public List<CartItem> findByUserId(Integer userId) {
        return em().createQuery(
                        "SELECT c FROM CartItem c WHERE c.user.id = :userId", CartItem.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    @Override
    public void clearCartByUserId(Integer userId) {
        em().createQuery(
                        "DELETE FROM CartItem c WHERE c.user.id = :userId")
                .setParameter("userId", userId)
                .executeUpdate();
    }
}
