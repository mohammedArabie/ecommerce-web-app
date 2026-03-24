package com.store.ecommerce.service;

import com.store.ecommerce.dto.OrderDto;
import com.store.ecommerce.entity.enums.OrderStatus;

import java.util.List;

public interface OrderService {
    void placeOrder(Integer userId);

    List<OrderDto> getOrderHistory(Integer userId);

    List<OrderDto> getAllOrders();

    List<OrderDto> searchOrdersByEmail(String email);

    void updateOrderStatus(Integer orderId, OrderStatus status);
}
