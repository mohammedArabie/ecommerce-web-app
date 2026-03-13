package com.store.ecommerce.repository;

import com.store.ecommerce.entity.OrderItem;

import java.util.List;

public interface OrderItemRepository extends Repository<OrderItem, Integer>{
    List<OrderItem> findOrderItemsByOrderId(Integer orderId);
}
