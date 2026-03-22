package com.store.ecommerce.service;

import com.store.ecommerce.dto.OrderDto;

import java.util.List;

public interface OrderService {
    void placeOrder(Integer userId);

    List<OrderDto> getOrderHistory(Integer userId);
}
