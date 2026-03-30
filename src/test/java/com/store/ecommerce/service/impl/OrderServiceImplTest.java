package com.store.ecommerce.service.impl;

import com.store.ecommerce.dto.OrderDto;
import com.store.ecommerce.entity.*;
import com.store.ecommerce.entity.enums.OrderStatus;
import com.store.ecommerce.entity.enums.UserRole;
import com.store.ecommerce.repository.CartItemRepository;
import com.store.ecommerce.repository.OrderRepository;
import com.store.ecommerce.repository.ProductRepository;
import com.store.ecommerce.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("OrderServiceImpl")
public class OrderServiceImplTest extends BaseServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private CartItemRepository cartItemRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ProductRepository productRepository;

    private OrderServiceImpl service;

    private User alice;
    private Category shades;
    private Product pA;
    private Product pB;

    @BeforeEach
    void setUp() {
        service = new OrderServiceImpl(orderRepository, cartItemRepository,
                userRepository, productRepository, transactionManager);
        alice = buildUser(1, "Alice", "alice@test.com", UserRole.CUSTOMER);
        shades = buildCategory(1, "Shades");
        pA = buildProduct(10, "Model-A", bd("100.00"), 10, shades);
        pB = buildProduct(20, "Model-B", bd("200.00"), 5, shades);
    }

    // ════════════════════════════════════════════════════════════════════════
    // placeOrder()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("placeOrder()")
    class PlaceOrder {

        @Test
        @DisplayName("happy path: order is saved, stock decremented, cart cleared")
        void successfulOrder() {
            CartItem ci = buildCartItem(alice, pA, 2);
            when(cartItemRepository.findByUserId(1)).thenReturn(List.of(ci));
            when(userRepository.findById(1)).thenReturn(alice);

            service.placeOrder(1);

            ArgumentCaptor<Order> orderCap = ArgumentCaptor.forClass(Order.class);
            verify(orderRepository).save(orderCap.capture());
            Order saved = orderCap.getValue();
            assertEquals(alice, saved.getUser());
            assertEquals(1, saved.getOrderItems().size());
            assertEquals(0, bd("200.00").compareTo(saved.getTotalAmount())); // 2 × 100

            assertEquals(8, pA.getStockQuantity()); // 10 - 2
            verify(productRepository).update(pA);
            verify(cartItemRepository).clearCartByUserId(1);
        }

        @Test
        @DisplayName("total is the sum of (price × qty) across all cart items")
        void correctTotalCalculation() {
            CartItem ci1 = buildCartItem(alice, pA, 3); // 3 × 100 = 300
            CartItem ci2 = buildCartItem(alice, pB, 1); // 1 × 200 = 200 → total = 500
            when(cartItemRepository.findByUserId(1)).thenReturn(List.of(ci1, ci2));
            when(userRepository.findById(1)).thenReturn(alice);

            service.placeOrder(1);

            ArgumentCaptor<Order> cap = ArgumentCaptor.forClass(Order.class);
            verify(orderRepository).save(cap.capture());
            assertEquals(0, bd("500.00").compareTo(cap.getValue().getTotalAmount()));
        }

        @Test
        @DisplayName("each CartItem is transformed into an OrderItem with priceAtPurchase = current price")
        void orderItemsMappedCorrectly() {
            CartItem ci = buildCartItem(alice, pA, 2);
            when(cartItemRepository.findByUserId(1)).thenReturn(List.of(ci));
            when(userRepository.findById(1)).thenReturn(alice);

            service.placeOrder(1);

            ArgumentCaptor<Order> cap = ArgumentCaptor.forClass(Order.class);
            verify(orderRepository).save(cap.capture());
            OrderItem item = cap.getValue().getOrderItems().get(0);
            assertEquals(2, item.getQuantity());
            assertEquals(pA, item.getProduct());
            assertEquals(0, pA.getPrice().compareTo(item.getPriceAtPurchase()));
        }

        @Test
        @DisplayName("stock is decremented independently for each product in the cart")
        void stockDecrementedPerProduct() {
            CartItem ci1 = buildCartItem(alice, pA, 3); // pA: 10 → 7
            CartItem ci2 = buildCartItem(alice, pB, 2); // pB:  5 → 3
            when(cartItemRepository.findByUserId(1)).thenReturn(List.of(ci1, ci2));
            when(userRepository.findById(1)).thenReturn(alice);

            service.placeOrder(1);

            assertEquals(7, pA.getStockQuantity());
            assertEquals(3, pB.getStockQuantity());
            verify(productRepository).update(pA);
            verify(productRepository).update(pB);
        }

        @Test
        @DisplayName("throws IllegalStateException when cart is empty")
        void emptyCart_throws() {
            when(cartItemRepository.findByUserId(1)).thenReturn(List.of());

            assertThrows(IllegalStateException.class, () -> service.placeOrder(1));
            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("throws IllegalStateException when requested qty exceeds available stock")
        void insufficientStock_throws() {
            pA.setStockQuantity(1);
            CartItem ci = buildCartItem(alice, pA, 5); // 5 > 1
            when(cartItemRepository.findByUserId(1)).thenReturn(List.of(ci));

            assertThrows(IllegalStateException.class, () -> service.placeOrder(1));
            verify(orderRepository, never()).save(any());
            verify(cartItemRepository, never()).clearCartByUserId(anyInt());
        }

        @Test
        @DisplayName("throws IllegalStateException when a product's stock is null")
        void nullStock_throws() {
            pA.setStockQuantity(null);
            CartItem ci = buildCartItem(alice, pA, 1);
            when(cartItemRepository.findByUserId(1)).thenReturn(List.of(ci));

            assertThrows(IllegalStateException.class, () -> service.placeOrder(1));
        }

        @Test
        @DisplayName("throws IllegalStateException when user does not exist")
        void userNotFound_throws() {
            CartItem ci = buildCartItem(alice, pA, 1);
            when(cartItemRepository.findByUserId(1)).thenReturn(List.of(ci));
            when(userRepository.findById(1)).thenReturn(null);

            assertThrows(IllegalStateException.class, () -> service.placeOrder(1));
            verify(orderRepository, never()).save(any());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // getOrderHistory()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("getOrderHistory()")
    class GetOrderHistory {

        @Test
        @DisplayName("returns mapped DTOs for all of a user's orders")
        void mapsOrders() {
            Order order = buildOrderWithItem(1, alice, pA, 2, bd("100.00"), OrderStatus.PENDING);
            when(orderRepository.findOrdersByUserId(1)).thenReturn(List.of(order));

            List<OrderDto> result = service.getOrderHistory(1);

            assertEquals(1, result.size());
            OrderDto dto = result.get(0);
            assertEquals(1, dto.getId());
            assertEquals(OrderStatus.PENDING, dto.getStatus());
            assertEquals(1, dto.getOrderItems().size());
            assertNotNull(dto.getUser());
            assertEquals("alice@test.com", dto.getUser().getEmail());
        }

        @Test
        @DisplayName("OrderItemDto contains correct quantity and priceAtPurchase")
        void itemDtoHasCorrectFields() {
            Order order = buildOrderWithItem(1, alice, pA, 3, bd("100.00"), OrderStatus.SHIPPED);
            when(orderRepository.findOrdersByUserId(1)).thenReturn(List.of(order));

            var itemDto = service.getOrderHistory(1).get(0).getOrderItems().get(0);

            assertEquals(3, itemDto.getQuantity());
            assertEquals(0, bd("100.00").compareTo(itemDto.getPriceAtPurchase()));
            assertEquals("Model-A", itemDto.getProduct().getName());
        }

        @Test
        @DisplayName("returns empty list when user has no orders")
        void noOrders_returnsEmpty() {
            when(orderRepository.findOrdersByUserId(anyInt())).thenReturn(List.of());
            assertTrue(service.getOrderHistory(1).isEmpty());
        }

        @Test
        @DisplayName("userDto is null in DTO when order.user is null")
        void nullUser_userDtoIsNull() {
            Order order = buildOrderWithItem(1, alice, pA, 1, bd("100.00"), OrderStatus.PENDING);
            order.setUser(null);
            when(orderRepository.findOrdersByUserId(1)).thenReturn(List.of(order));

            assertNull(service.getOrderHistory(1).get(0).getUser());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // getAllOrders()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("getAllOrders()")
    class GetAllOrders {

        @Test
        @DisplayName("returns DTOs for every order across all users")
        void returnsAllOrders() {
            User bob = buildUser(2, "Bob", "bob@test.com", UserRole.CUSTOMER);
            when(orderRepository.findAllOrders()).thenReturn(List.of(
                    buildOrderWithItem(1, alice, pA, 1, bd("100.00"), OrderStatus.PENDING),
                    buildOrderWithItem(2, bob, pB, 1, bd("200.00"), OrderStatus.SHIPPED)
            ));

            List<OrderDto> result = service.getAllOrders();

            assertEquals(2, result.size());
            assertEquals(1, result.get(0).getId());
            assertEquals(2, result.get(1).getId());
        }

        @Test
        @DisplayName("returns empty list when no orders exist")
        void noOrders_returnsEmpty() {
            when(orderRepository.findAllOrders()).thenReturn(List.of());
            assertTrue(service.getAllOrders().isEmpty());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // searchOrdersByEmail()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("searchOrdersByEmail()")
    class SearchOrdersByEmail {

        @Test
        @DisplayName("returns orders for the matching email")
        void matchingEmail_returnsOrders() {
            when(orderRepository.findByUserEmail("alice@test.com")).thenReturn(
                    List.of(buildOrderWithItem(1, alice, pA, 1, bd("100.00"), OrderStatus.PENDING)));

            List<OrderDto> result = service.searchOrdersByEmail("alice@test.com");

            assertEquals(1, result.size());
            assertEquals("alice@test.com", result.get(0).getUser().getEmail());
        }

        @Test
        @DisplayName("returns empty list when no orders match the email")
        void noMatch_returnsEmpty() {
            when(orderRepository.findByUserEmail(anyString())).thenReturn(List.of());
            assertTrue(service.searchOrdersByEmail("ghost@test.com").isEmpty());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // updateOrderStatus()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("updateOrderStatus()")
    class UpdateOrderStatus {

        @Test
        @DisplayName("sets new status on the entity and calls repository.update()")
        void updatesStatus() {
            Order order = buildOrderWithItem(1, alice, pA, 1, bd("100.00"), OrderStatus.PENDING);
            when(orderRepository.findById(1)).thenReturn(order);

            service.updateOrderStatus(1, OrderStatus.SHIPPED);

            assertEquals(OrderStatus.SHIPPED, order.getStatus());
            verify(orderRepository).update(order);
        }

        @Test
        @DisplayName("transitions through every possible OrderStatus without throwing")
        void allStatusTransitions_noException() {
            for (OrderStatus newStatus : OrderStatus.values()) {
                Order order = buildOrderWithItem(1, alice, pA, 1, bd("100.00"), OrderStatus.PENDING);
                when(orderRepository.findById(1)).thenReturn(order);

                assertDoesNotThrow(() -> service.updateOrderStatus(1, newStatus));
                assertEquals(newStatus, order.getStatus());
            }
        }

        @Test
        @DisplayName("throws IllegalArgumentException when orderId does not exist")
        void orderNotFound_throwsIllegalArgument() {
            when(orderRepository.findById(anyInt())).thenReturn(null);
            assertThrows(IllegalArgumentException.class,
                    () -> service.updateOrderStatus(999, OrderStatus.SHIPPED));
            verify(orderRepository, never()).update(any());
        }
    }
}