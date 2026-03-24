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
                        "SELECT DISTINCT o FROM Order o " +
                                "JOIN FETCH o.orderItems oi " +
                                "JOIN FETCH oi.product p " +
                                "WHERE o.user.id = :userId " +
                                "ORDER BY o.createdAt DESC", Order.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    @Override
    public List<Order> findByUserEmail(String email) {
        return em().createQuery(
                        "SELECT DISTINCT o FROM Order o " +
                                "JOIN FETCH o.orderItems oi " +
                                "JOIN FETCH oi.product p " +
                                "JOIN FETCH o.user u " +
                                "WHERE u.email = :email", Order.class)
                .setParameter("email", email)
                .getResultList();
    }

    @Override
    public List<Order> findAllOrders() {
        return em().createQuery(
                        "SELECT DISTINCT o FROM Order o " +
                                "JOIN FETCH o.orderItems oi " +
                                "JOIN FETCH oi.product p " +
                                "ORDER BY o.createdAt DESC", Order.class)
                .getResultList();
    }
}
