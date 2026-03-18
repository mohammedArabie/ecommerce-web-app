package com.store.ecommerce.service.impl;

import com.store.ecommerce.dto.OrderDto;
import com.store.ecommerce.dto.OrderItemDto;
import com.store.ecommerce.dto.ProductDTO;

import com.store.ecommerce.entity.Order;
import com.store.ecommerce.persistence.transaction.TransactionManager;
import com.store.ecommerce.repository.OrderRepository;
import com.store.ecommerce.service.OrderService;

import java.util.List;
import java.util.stream.Collectors;

public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final TransactionManager transactionManager;

    public OrderServiceImpl(OrderRepository orderRepository, TransactionManager transactionManager) {
        this.orderRepository = orderRepository;
        this.transactionManager = transactionManager;
    }

    @Override
    public List<OrderDto> getOrderHistory(Integer userId) {
        return transactionManager.executeReadOnly(() -> {
            List<Order> rawOrders = orderRepository.findOrdersByUserId(userId);
            return rawOrders.stream().map(order -> new OrderDto(
                    order.getId(),
                    null,
                    order.getTotalAmount(),
                    order.getStatus(),
                    order.getCreatedAt(),
                    order.getOrderItems().stream().map(item -> new OrderItemDto(
                            item.getId(),
                            new ProductDTO(
                                    item.getProduct().getId(),
                                    item.getProduct().getName(),
                                    item.getProduct().getDescription(),
                                    item.getProduct().getImageUrl(),
                                    item.getProduct().getPrice()
                            ),
                            item.getQuantity(),
                            item.getPriceAtPurchase()

                    )).collect(Collectors.toList())

            )).collect(Collectors.toList());
        });
    }
}