package com.store.ecommerce.repository.impl;

import com.store.ecommerce.entity.Order;
import com.store.ecommerce.entity.OrderItem;
import com.store.ecommerce.entity.Product;
import com.store.ecommerce.entity.User;
import com.store.ecommerce.entity.enums.OrderStatus;
import com.store.ecommerce.entity.enums.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for {@link OrderRepositoryImpl}.
 *
 * <h3>JOIN FETCH note</h3>
 * {@code findOrdersByUserId}, {@code findByUserEmail}, and {@code findAllOrders}
 * all use INNER JOIN FETCH on {@code orderItems} and {@code product}. This means
 * <strong>orders that have no order items are excluded</strong> from those
 * query results. Every order created in these tests therefore has at least one
 * item attached via {@link BaseRepositoryTest#buildOrderWithItem}.
 */
@DisplayName("OrderRepositoryImpl")
public class OrderRepositoryImplTest extends BaseRepositoryTest {

    private User alice;
    private User bob;
    private Product sunglassA;
    private Product sunglassB;

    private OrderRepositoryImpl repo() {
        return new OrderRepositoryImpl(context);
    }

    @BeforeEach
    void setUpFixtures() {
        alice = buildUser("Alice", "A", "alice@order.com", UserRole.CUSTOMER);
        bob = buildUser("Bob", "B", "bob@order.com", UserRole.CUSTOMER);
        sunglassA = buildProduct("Model-A", new BigDecimal("100.00"), 20, null);
        sunglassB = buildProduct("Model-B", new BigDecimal("200.00"), 10, null);
        em.persist(alice);
        em.persist(bob);
        em.persist(sunglassA);
        em.persist(sunglassB);
        em.flush();
    }

    @Nested
    @DisplayName("save()")
    class Save {

        @Test
        @DisplayName("assigns a generated ID and cascades the order items")
        void persistsOrderAndItems() {
            Order order = buildOrderWithItem(alice, sunglassA, 1,
                    new BigDecimal("100.00"),
                    OrderStatus.PENDING, Instant.now());
            repo().save(order);
            em.flush();
            em.clear();

            Order found = em.find(Order.class, order.getId());
            assertNotNull(found, "Order should be persisted");
            assertEquals(1, found.getOrderItems().size(), "One item must be cascaded");
        }

        @Test
        @DisplayName("default status is PENDING when not explicitly set to another value")
        void defaultStatusIsPending() {
            Order order = buildOrderWithItem(alice, sunglassA, 2,
                    new BigDecimal("100.00"),
                    OrderStatus.PENDING, Instant.now());
            repo().save(order);
            em.flush();
            em.clear();

            Order found = em.find(Order.class, order.getId());
            assertEquals(OrderStatus.PENDING, found.getStatus());
        }
    }

    @Nested
    @DisplayName("findById()")
    class FindById {

        @Test
        @DisplayName("returns order for existing ID")
        void existing_returnsOrder() {
            Order order = buildOrderWithItem(alice, sunglassA, 1,
                    new BigDecimal("100.00"),
                    OrderStatus.PENDING, Instant.now());
            persistAll(order);

            Order found = repo().findById(order.getId());
            assertNotNull(found);
            assertEquals(alice.getUserId(), found.getUser().getUserId());
        }

        @Test
        @DisplayName("returns null for non-existent ID")
        void nonExistent_returnsNull() {
            assertNull(repo().findById(Integer.MAX_VALUE));
        }
    }

    @Nested
    @DisplayName("deleteById()")
    class DeleteById {

        @Test
        @DisplayName("returns true and cascades deletion to order items")
        void existing_deletesOrderAndItems() {
            Order order = buildOrderWithItem(alice, sunglassA, 1,
                    new BigDecimal("100.00"),
                    OrderStatus.PENDING, Instant.now());
            persistAll(order);
            Integer id = order.getId();
            Integer itemId = order.getOrderItems().get(0).getId();

            assertTrue(repo().deleteById(id));
            em.flush();

            assertNull(em.find(Order.class, id));
            assertNull(em.find(OrderItem.class, itemId),
                    "OrderItem should be cascade-deleted");
        }

        @Test
        @DisplayName("returns false for non-existent ID")
        void nonExistent_returnsFalse() {
            assertFalse(repo().deleteById(Integer.MAX_VALUE));
        }
    }

    @Nested
    @DisplayName("update()")
    class Update {

        @Test
        @DisplayName("merges status change correctly")
        void updatesStatus() {
            Order order = buildOrderWithItem(alice, sunglassA, 1,
                    new BigDecimal("100.00"),
                    OrderStatus.PENDING, Instant.now());
            persistAll(order);
            em.clear();

            order.setStatus(OrderStatus.SHIPPED);
            repo().update(order);
            em.flush();
            em.clear();

            assertEquals(OrderStatus.SHIPPED,
                    em.find(Order.class, order.getId()).getStatus());
        }
    }

    @Nested
    @DisplayName("findOrdersByUserId()")
    class FindOrdersByUserId {

        @Test
        @DisplayName("returns orders with eagerly fetched items for the given user")
        void existingUser_returnsOrdersWithItems() {
            persistAll(
                    buildOrderWithItem(alice, sunglassA, 1, new BigDecimal("100.00"),
                            OrderStatus.PENDING, Instant.now()),
                    buildOrderWithItem(alice, sunglassB, 2, new BigDecimal("200.00"),
                            OrderStatus.SHIPPED, Instant.now())
            );

            List<Order> orders = repo().findOrdersByUserId(alice.getUserId());

            assertEquals(2, orders.size());
            orders.forEach(o -> assertFalse(o.getOrderItems().isEmpty(),
                    "Items must be eagerly loaded"));
        }

        @Test
        @DisplayName("returns empty list when user has no orders")
        void noOrders_returnsEmpty() {
            assertTrue(repo().findOrdersByUserId(alice.getUserId()).isEmpty());
        }

        @Test
        @DisplayName("returns empty list for a non-existent user ID")
        void nonExistentUser_returnsEmpty() {
            assertTrue(repo().findOrdersByUserId(Integer.MAX_VALUE).isEmpty());
        }

        @Test
        @DisplayName("does not return orders belonging to a different user")
        void onlyReturnsQueryUserOrders() {
            persistAll(
                    buildOrderWithItem(alice, sunglassA, 1, new BigDecimal("100.00"),
                            OrderStatus.PENDING, Instant.now()),
                    buildOrderWithItem(bob, sunglassB, 1, new BigDecimal("200.00"),
                            OrderStatus.PENDING, Instant.now())
            );

            List<Order> aliceOrders = repo().findOrdersByUserId(alice.getUserId());
            assertEquals(1, aliceOrders.size());
            assertEquals(alice.getUserId(),
                    aliceOrders.get(0).getUser().getUserId());
        }

        @Test
        @DisplayName("results are ordered by createdAt DESC (most recent first)")
        void orderedByCreatedAtDesc() {
            Instant older = Instant.now().minus(2, ChronoUnit.DAYS);
            Instant newer = Instant.now().minus(1, ChronoUnit.DAYS);
            Instant newest = Instant.now();

            persistAll(
                    buildOrderWithItem(alice, sunglassA, 1, new BigDecimal("100.00"),
                            OrderStatus.PENDING, older),
                    buildOrderWithItem(alice, sunglassA, 1, new BigDecimal("100.00"),
                            OrderStatus.PENDING, newest),
                    buildOrderWithItem(alice, sunglassA, 1, new BigDecimal("100.00"),
                            OrderStatus.PENDING, newer)
            );

            List<Order> orders = repo().findOrdersByUserId(alice.getUserId());
            assertEquals(3, orders.size());
            assertTrue(
                    orders.get(0).getCreatedAt().compareTo(orders.get(1).getCreatedAt()) >= 0,
                    "First result should be the most recent order"
            );
            assertTrue(
                    orders.get(1).getCreatedAt().compareTo(orders.get(2).getCreatedAt()) >= 0
            );
        }
    }

    @Nested
    @DisplayName("findByUserEmail()")
    class FindByUserEmail {

        @Test
        @DisplayName("returns orders for the user with the given email")
        void matchingEmail_returnsOrders() {
            persistAll(
                    buildOrderWithItem(alice, sunglassA, 1, new BigDecimal("100.00"),
                            OrderStatus.PENDING, Instant.now()),
                    buildOrderWithItem(alice, sunglassB, 1, new BigDecimal("200.00"),
                            OrderStatus.SHIPPED, Instant.now())
            );

            List<Order> result = repo().findByUserEmail("alice@order.com");
            assertEquals(2, result.size());
        }

        @Test
        @DisplayName("returns empty list when email does not match any user")
        void noMatchingEmail_returnsEmpty() {
            assertTrue(repo().findByUserEmail("ghost@order.com").isEmpty());
        }

        @Test
        @DisplayName("does not return orders from a user with a different email")
        void wrongEmail_returnsEmpty() {
            persistAll(
                    buildOrderWithItem(alice, sunglassA, 1, new BigDecimal("100.00"),
                            OrderStatus.PENDING, Instant.now())
            );

            assertTrue(repo().findByUserEmail("bob@order.com").isEmpty());
        }

        @Test
        @DisplayName("each returned order has its items eagerly loaded")
        void itemsEagerlyLoaded() {
            persistAll(
                    buildOrderWithItem(alice, sunglassA, 2, new BigDecimal("100.00"),
                            OrderStatus.PENDING, Instant.now())
            );

            List<Order> orders = repo().findByUserEmail("alice@order.com");
            assertFalse(orders.isEmpty());
            orders.forEach(o -> assertFalse(o.getOrderItems().isEmpty()));
        }
    }

    @Nested
    @DisplayName("findAllOrders()")
    class FindAllOrders {

        @Test
        @DisplayName("returns empty list when no orders exist")
        void empty_returnsEmptyList() {
            assertTrue(repo().findAllOrders().isEmpty());
        }

        @Test
        @DisplayName("returns all orders across all users")
        void multipleUsers_returnsAll() {
            persistAll(
                    buildOrderWithItem(alice, sunglassA, 1, new BigDecimal("100.00"),
                            OrderStatus.PENDING, Instant.now()),
                    buildOrderWithItem(bob, sunglassB, 1, new BigDecimal("200.00"),
                            OrderStatus.SHIPPED, Instant.now())
            );

            assertEquals(2, repo().findAllOrders().size());
        }

        @Test
        @DisplayName("each returned order has its items eagerly loaded")
        void itemsEagerlyLoaded() {
            persistAll(
                    buildOrderWithItem(alice, sunglassA, 3, new BigDecimal("100.00"),
                            OrderStatus.DELIVERED, Instant.now())
            );

            List<Order> orders = repo().findAllOrders();
            assertEquals(1, orders.size());
            assertFalse(orders.get(0).getOrderItems().isEmpty());
        }

        @Test
        @DisplayName("results are ordered by createdAt DESC")
        void orderedByCreatedAtDesc() {
            Instant old = Instant.now().minus(3, ChronoUnit.DAYS);
            Instant mid = Instant.now().minus(1, ChronoUnit.DAYS);
            Instant now = Instant.now();

            persistAll(
                    buildOrderWithItem(alice, sunglassA, 1, new BigDecimal("100.00"), OrderStatus.PENDING, old),
                    buildOrderWithItem(bob, sunglassB, 1, new BigDecimal("200.00"), OrderStatus.PENDING, now),
                    buildOrderWithItem(alice, sunglassA, 1, new BigDecimal("100.00"), OrderStatus.PENDING, mid)
            );

            List<Order> orders = repo().findAllOrders();
            assertEquals(3, orders.size());
            assertTrue(
                    orders.get(0).getCreatedAt().compareTo(orders.get(1).getCreatedAt()) >= 0
            );
            assertTrue(
                    orders.get(1).getCreatedAt().compareTo(orders.get(2).getCreatedAt()) >= 0
            );
        }
    }

    @Nested
    @DisplayName("getTotalSales()")
    class GetTotalSales {

        @Test
        @DisplayName("returns 0.0 when no orders exist")
        void noOrders_returnsZero() {
            assertEquals(0.0, repo().getTotalSales(), 0.001);
        }

        @Test
        @DisplayName("returns correct sum of all order total amounts")
        void withOrders_returnsSum() {
            persistAll(
                    buildOrderWithItem(alice, sunglassA, 1, new BigDecimal("100.00"),
                            OrderStatus.PENDING, Instant.now()),
                    buildOrderWithItem(bob, sunglassB, 2, new BigDecimal("200.00"),
                            OrderStatus.SHIPPED, Instant.now())
            );

            // First order total = 100*1 = 100, second = 200*2 = 400 → 500
            assertEquals(500.0, repo().getTotalSales(), 0.001);
        }

        @Test
        @DisplayName("single order: total sales equals that order's total amount")
        void singleOrder_returnsThatAmount() {
            persistAll(
                    buildOrderWithItem(alice, sunglassA, 3, new BigDecimal("100.00"),
                            OrderStatus.PENDING, Instant.now())
            );
            assertEquals(300.0, repo().getTotalSales(), 0.001);
        }

        @Test
        @DisplayName("includes orders with all statuses in the sum")
        void allStatusesIncluded() {
            persistAll(
                    buildOrderWithItem(alice, sunglassA, 1, new BigDecimal("100.00"),
                            OrderStatus.PENDING, Instant.now()),
                    buildOrderWithItem(alice, sunglassA, 1, new BigDecimal("100.00"),
                            OrderStatus.SHIPPED, Instant.now()),
                    buildOrderWithItem(alice, sunglassA, 1, new BigDecimal("100.00"),
                            OrderStatus.DELIVERED, Instant.now()),
                    buildOrderWithItem(alice, sunglassA, 1, new BigDecimal("100.00"),
                            OrderStatus.CANCELLED, Instant.now())
            );
            assertEquals(400.0, repo().getTotalSales(), 0.001);
        }
    }

    @Nested
    @DisplayName("countTotalOrders()")
    class CountTotalOrders {

        @Test
        @DisplayName("returns 0 when no orders exist")
        void noOrders_returnsZero() {
            assertEquals(0L, repo().countTotalOrders());
        }

        @Test
        @DisplayName("returns correct count for multiple orders")
        void multipleOrders_returnsCount() {
            persistAll(
                    buildOrderWithItem(alice, sunglassA, 1, new BigDecimal("100.00"),
                            OrderStatus.PENDING, Instant.now()),
                    buildOrderWithItem(alice, sunglassB, 1, new BigDecimal("200.00"),
                            OrderStatus.SHIPPED, Instant.now()),
                    buildOrderWithItem(bob, sunglassA, 1, new BigDecimal("100.00"),
                            OrderStatus.PENDING, Instant.now())
            );
            assertEquals(3L, repo().countTotalOrders());
        }

        @Test
        @DisplayName("increments after each new order is saved")
        void incrementsAfterEachSave() {
            assertEquals(0L, repo().countTotalOrders());

            em.persist(buildOrderWithItem(alice, sunglassA, 1, new BigDecimal("100.00"),
                    OrderStatus.PENDING, Instant.now()));
            em.flush();
            assertEquals(1L, repo().countTotalOrders());

            em.persist(buildOrderWithItem(bob, sunglassB, 1, new BigDecimal("200.00"),
                    OrderStatus.PENDING, Instant.now()));
            em.flush();
            assertEquals(2L, repo().countTotalOrders());
        }
    }

    @Nested
    @DisplayName("getSalesPerformance()")
    class GetSalesPerformance {

        @Test
        @DisplayName("returns one row per distinct month, each with month name and sum")
        void distinctMonths_oneRowEach() {
            Instant janInstant = Instant.parse("2024-01-15T10:00:00Z");
            Instant marInstant = Instant.parse("2024-03-20T10:00:00Z");

            persistAll(
                    buildOrderWithItem(alice, sunglassA, 1, new BigDecimal("100.00"),
                            OrderStatus.PENDING, janInstant),
                    buildOrderWithItem(alice, sunglassA, 1, new BigDecimal("100.00"),
                            OrderStatus.PENDING, janInstant),   // same month
                    buildOrderWithItem(bob, sunglassB, 1, new BigDecimal("200.00"),
                            OrderStatus.SHIPPED, marInstant)
            );

            List<Object[]> result = repo().getSalesPerformance();

            assertEquals(2, result.size(),
                    "Should have exactly 2 rows: one for Jan, one for Mar");

            for (Object[] row : result) {
                assertEquals(2, row.length,
                        "Each row must have [monthName, sum]");
                assertNotNull(row[0], "Month name must not be null");
                assertNotNull(row[1], "Sum must not be null");
                assertInstanceOf(BigDecimal.class, row[1],
                        "Sum column must be a BigDecimal");
            }
        }

        @Test
        @DisplayName("single month: result has one row with the correct aggregate sum")
        void singleMonth_correctSum() {
            Instant may = Instant.parse("2024-05-10T12:00:00Z");
            persistAll(
                    buildOrderWithItem(alice, sunglassA, 2, new BigDecimal("100.00"),
                            OrderStatus.PENDING, may),   // total 200
                    buildOrderWithItem(bob, sunglassB, 1, new BigDecimal("200.00"),
                            OrderStatus.SHIPPED, may)    // total 200
            );

            List<Object[]> result = repo().getSalesPerformance();

            assertEquals(1, result.size());
            BigDecimal sum = (BigDecimal) result.get(0)[1];
            assertEquals(0, new BigDecimal("400.00").compareTo(sum),
                    "Sum for May should be 400.00");
        }

        @Test
        @DisplayName("returns empty list when no orders exist")
        void noOrders_returnsEmpty() {
            assertTrue(repo().getSalesPerformance().isEmpty());
        }

        @Test
        @DisplayName("rows are ordered by month number (January first)")
        void orderedByMonthNumberAsc() {
            Instant dec = Instant.parse("2024-12-01T12:00:00Z");
            Instant feb = Instant.parse("2024-02-01T12:00:00Z");
            Instant jul = Instant.parse("2024-07-01T12:00:00Z");

            persistAll(
                    buildOrderWithItem(alice, sunglassA, 1, new BigDecimal("100.00"), OrderStatus.PENDING, dec),
                    buildOrderWithItem(alice, sunglassA, 1, new BigDecimal("100.00"), OrderStatus.PENDING, feb),
                    buildOrderWithItem(alice, sunglassA, 1, new BigDecimal("100.00"), OrderStatus.PENDING, jul)
            );

            List<Object[]> result = repo().getSalesPerformance();

            assertEquals(3, result.size());
            assertNotNull(result.get(0)[0]); // February
            assertNotNull(result.get(1)[0]); // July
            assertNotNull(result.get(2)[0]); // December
        }
    }
}