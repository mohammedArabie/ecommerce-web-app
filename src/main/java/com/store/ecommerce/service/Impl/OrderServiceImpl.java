package com.store.ecommerce.service.impl;

import com.store.ecommerce.entity.CartItem;
import com.store.ecommerce.entity.Order;
import com.store.ecommerce.entity.OrderItem;
import com.store.ecommerce.entity.User;
import com.store.ecommerce.persistence.transaction.TransactionManager;
import com.store.ecommerce.repository.CartItemRepository;
import com.store.ecommerce.repository.OrderRepository;
import com.store.ecommerce.repository.UserRepository;
import com.store.ecommerce.service.OrderService;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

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
}