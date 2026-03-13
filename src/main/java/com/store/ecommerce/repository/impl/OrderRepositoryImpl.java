package com.store.ecommerce.repository.impl;

import com.store.ecommerce.entity.Order;
import com.store.ecommerce.repository.OrderRepository;
import jakarta.persistence.EntityManager;

import java.util.List;

public class OrderRepositoryImpl extends JpaRepository<Order, Integer>
        implements OrderRepository {
    public OrderRepositoryImpl(EntityManager entityManager) {
        super(entityManager, Order.class);
    }

    @Override
    public List<Order> findOrdersByUserId(Integer userId) {
        return entityManager.createQuery(
                "SELECT o FROM Order o WHERE o.user.id = :userId", Order.class)
                .setParameter("userId", userId)
                .getResultList();
    }
}
