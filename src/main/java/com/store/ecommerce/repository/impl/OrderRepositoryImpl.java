package com.store.ecommerce.repository.impl;

import com.store.ecommerce.entity.Order;
import com.store.ecommerce.persistence.EntityManagerContext;
import com.store.ecommerce.repository.OrderRepository;

import java.math.BigDecimal;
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

    @Override
    public Double getTotalSales() {
        String jpql = "SELECT SUM(o.totalAmount) FROM Order o";
        BigDecimal result = em().createQuery(jpql, BigDecimal.class).getSingleResult();
        return (result != null) ? result.doubleValue() : 0.0;
    }

    @Override
    public Long countTotalOrders() {
        String jpql = "SELECT COUNT(o) FROM Order o";
        return em().createQuery(jpql, Long.class).getSingleResult();
    }

    @Override
    public List<Object[]> getSalesPerformance() {
        String jpql = "SELECT FUNCTION('MONTHNAME', o.createdAt), SUM(o.totalAmount) " +
                "FROM Order o " +
                "GROUP BY FUNCTION('MONTH', o.createdAt), FUNCTION('MONTHNAME', o.createdAt) " +
                "ORDER BY FUNCTION('MONTH', o.createdAt) ASC";

        return em().createQuery(jpql)
                .getResultList();
    }
}
