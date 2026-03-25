package com.store.ecommerce.service.impl;

import com.store.ecommerce.dto.OrderDto;
import com.store.ecommerce.dto.OrderItemDto;
import com.store.ecommerce.dto.ProductDTO;
import com.store.ecommerce.dto.UserDto;
import com.store.ecommerce.entity.*;
import com.store.ecommerce.entity.enums.OrderStatus;
import com.store.ecommerce.persistence.transaction.TransactionManager;
import com.store.ecommerce.repository.CartItemRepository;
import com.store.ecommerce.repository.OrderRepository;
import com.store.ecommerce.repository.UserRepository;
import com.store.ecommerce.service.OrderService;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final TransactionManager transactionManager;

    public OrderServiceImpl(OrderRepository orderRepository,
                            CartItemRepository cartItemRepository,
                            UserRepository userRepository,
                            TransactionManager transactionManager) {
        this.orderRepository = orderRepository;
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.transactionManager = transactionManager;
    }

    @Override
    public void placeOrder(Integer userId) {
        transactionManager.execute(() -> {
            List<CartItem> cartItems = cartItemRepository.findByUserId(userId);
            if (cartItems == null || cartItems.isEmpty()) {
                throw new IllegalStateException("Cannot place order: cart is empty.");
            }

            User user = userRepository.findById(userId);

            BigDecimal total = cartItems.stream()
                    .map(ci -> ci.getProduct().getPrice()
                            .multiply(BigDecimal.valueOf(ci.getQuantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            Order order = new Order();
            order.setUser(user);
            order.setTotalAmount(total);
            order.setCreatedAt(Instant.now());

            for (CartItem cartItem : cartItems) {
                OrderItem item = new OrderItem();
                item.setProduct(cartItem.getProduct());
                item.setQuantity(cartItem.getQuantity());
                item.setPriceAtPurchase(cartItem.getProduct().getPrice());
                order.addOrderItem(item);
            }

            orderRepository.save(order);
            cartItemRepository.clearCartByUserId(userId);
        });
    }

    @Override
    public List<OrderDto> getOrderHistory(Integer userId) {
        List<Order> rawOrders = transactionManager.executeReadOnly(() -> {
            return orderRepository.findOrdersByUserId(userId);
        });
        return rawOrders.stream().map(order -> new OrderDto(
                order.getId(),
                null,
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt(),
                order.getOrderItems().stream().map(item -> new OrderItemDto(
                        item.getId(),
                        fromOrderItemToProductDto(item),
                        item.getQuantity(),
                        item.getPriceAtPurchase()
                )).collect(Collectors.toList())
        )).collect(Collectors.toList());
    }

    public static ProductDTO fromOrderItemToProductDto(OrderItem item) {

        Product product = item.getProduct();
        return new ProductDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getImageUrl(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getCategory().getName()
        );
    }

    @Override
    public List<OrderDto> getAllOrders() {
        return transactionManager.executeReadOnly(() ->
                orderRepository.findAllOrders()
                        .stream()
                        .map(this::mapToOrderDto)
                        .collect(Collectors.toList())
        );
    }

    @Override
    public List<OrderDto> searchOrdersByEmail(String email) {
        return transactionManager.executeReadOnly(() ->
                orderRepository.findByUserEmail(email)
                        .stream()
                        .map(this::mapToOrderDto)
                        .collect(Collectors.toList())
        );
    }

    @Override
    public void updateOrderStatus(Integer orderId, OrderStatus status) {
        transactionManager.execute(() -> {
            Order order = orderRepository.findById(orderId);
            if (order == null) throw new IllegalArgumentException("Order not found: " + orderId);
            order.setStatus(status);
            orderRepository.update(order);
        });
    }

    private OrderDto mapToOrderDto(Order order) {
        UserDto userDto = order.getUser() != null
                ? new UserDto(order.getUser().getUserId(), order.getUser().getEmail())
                : null;

        List<OrderItemDto> items = order.getOrderItems().stream()
                .map(item -> new OrderItemDto(
                        item.getId(),
                        fromOrderItemToProductDto(item),
                        item.getQuantity(),
                        item.getPriceAtPurchase()
                ))
                .collect(Collectors.toList());

        return new OrderDto(
                order.getId(), userDto, order.getTotalAmount(),
                order.getStatus(), order.getCreatedAt(), items
        );
    }
}