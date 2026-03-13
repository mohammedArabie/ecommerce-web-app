package com.store.ecommerce.repository.impl;

import com.store.ecommerce.entity.OrderItem;
import com.store.ecommerce.repository.OrderItemRepository;
import jakarta.persistence.EntityManager;

import java.util.List;

public class OrderItemRepositoryImpl extends JpaRepository<OrderItem, Integer>
        implements OrderItemRepository {


    public OrderItemRepositoryImpl(EntityManager entityManager) {
        super(entityManager, OrderItem.class);
    }

    @Override
    public List<OrderItem> findOrderItemsByOrderId(Integer orderId) {
        return entityManager.createQuery(
                "SELECT oi FROM OrderItem oi WHERE oi.order.id = :orderId", OrderItem.class)
                .setParameter("orderId", orderId)
                .getResultList();
    }
}
