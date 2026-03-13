package com.store.ecommerce.repository;

import com.store.ecommerce.entity.Order;

import java.util.List;

public interface OrderRepository extends FullRepository<Order, Integer> {
    List<Order> findOrdersByUserId(Integer userId);
}
