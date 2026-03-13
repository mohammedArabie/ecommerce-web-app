package com.store.ecommerce.repository.impl;

import com.store.ecommerce.entity.Order;
import com.store.ecommerce.persistence.EntityManagerContext;
import com.store.ecommerce.repository.OrderRepository;

import java.util.List;

public class OrderRepositoryImpl extends FullRepositoryImpl<Order, Integer>
        implements OrderRepository {
    public OrderRepositoryImpl(EntityManagerContext entityManagerContext) {
        super(entityManagerContext, Order.class);
    }

    @Override
    public List<Order> findOrdersByUserId(Integer userId) {
        return em().createQuery(
                        "SELECT o FROM Order o WHERE o.user.id = :userId", Order.class)
                .setParameter("userId", userId)
                .getResultList();
    }
}
