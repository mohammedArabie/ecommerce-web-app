package com.store.ecommerce.service.impl;

import com.store.ecommerce.dto.CartSummary;
import com.store.ecommerce.entity.*;
import com.store.ecommerce.entity.enums.UserRole;
import com.store.ecommerce.repository.CartItemRepository;
import com.store.ecommerce.repository.ProductRepository;
import com.store.ecommerce.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@DisplayName("CartServiceImpl")
public class CartServiceImplTest extends BaseServiceTest {

    private static final double TAX_RATE = 0.08;
    private static final double SHIPPING_FEE = 9.99;
    private static final double FREE_SHIP_MIN = 1000.0;

    @Mock
    private CartItemRepository cartItemRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private UserRepository userRepository;

    private CartServiceImpl service;

    private User alice;
    private Category cat;
    private Product productA;   // $100, stock=5
    private Product productB;   // $200, stock=3

    @BeforeEach
    void setUp() {
        service = new CartServiceImpl(cartItemRepository, productRepository,
                userRepository, transactionManager);
        alice = buildUser(1, "Alice", "alice@test.com", UserRole.CUSTOMER);
        cat = buildCategory(1, "Shades");
        productA = buildProduct(10, "Model-A", bd("100.00"), 5, cat);
        productB = buildProduct(11, "Model-B", bd("200.00"), 3, cat);
    }

    // ════════════════════════════════════════════════════════════════════════
    // getCartSummary()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("getCartSummary()")
    class GetCartSummary {

        @Test
        @DisplayName("empty cart returns all-zero summary")
        void emptyCart_allZeroSummary() {
            when(cartItemRepository.findByUserId(1)).thenReturn(List.of());

            CartSummary s = service.getCartSummary(1);

            assertEquals(0, s.getItemCount());
            assertEquals(0.0, s.getSubtotal(), 0.001);
            assertEquals(0.0, s.getTax(), 0.001);
            assertEquals(0.0, s.getTotal(), 0.001);
        }

        @Test
        @DisplayName("calculates subtotal, tax, shipping, and total correctly")
        void correctFinancialCalculation() {
            CartItem ci = buildCartItem(alice, productA, 2);   // 2 × $100 = $200
            when(cartItemRepository.findByUserId(1)).thenReturn(List.of(ci));

            CartSummary s = service.getCartSummary(1);

            assertEquals(2, s.getItemCount());
            assertEquals(200.0, s.getSubtotal(), 0.001);
            assertEquals(200.0 * TAX_RATE, s.getTax(), 0.001);
            assertEquals(SHIPPING_FEE, s.getShipping(), 0.001);
            assertEquals(200.0 + (200.0 * TAX_RATE) + SHIPPING_FEE, s.getTotal(), 0.001);
        }

        @Test
        @DisplayName("shipping is free when subtotal meets the free-shipping threshold")
        void freeShippingThreshold_zeroCost() {
            productA.setStockQuantity(20);
            CartItem ci = buildCartItem(alice, productA, 11);  // 11 × $100 = $1100 ≥ threshold
            when(cartItemRepository.findByUserId(1)).thenReturn(List.of(ci));

            assertEquals(0.0, service.getCartSummary(1).getShipping(), 0.001);
        }

        @Test
        @DisplayName("out-of-stock item is deleted from DB and excluded from summary")
        void outOfStockItem_deletedAndExcluded() {
            productA.setStockQuantity(0);
            CartItem ci = buildCartItem(alice, productA, 2);
            when(cartItemRepository.findByUserId(1)).thenReturn(List.of(ci));

            CartSummary s = service.getCartSummary(1);

            verify(cartItemRepository).deleteById(ci.getId());
            assertEquals(0, s.getItemCount());
        }

        @Test
        @DisplayName("item qty is capped to stock, cart item updated, and summary reflects capped qty")
        void overStockItem_qtyClampedAndUpdated() {
            productA.setStockQuantity(3);
            CartItem ci = buildCartItem(alice, productA, 5);  // 5 > stock=3
            when(cartItemRepository.findByUserId(1)).thenReturn(List.of(ci));

            CartSummary s = service.getCartSummary(1);

            verify(cartItemRepository).update(ci);
            assertEquals(3, s.getItemCount());
            assertEquals(300.0, s.getSubtotal(), 0.001);
        }

        @Test
        @DisplayName("valid items are not deleted or updated")
        void validItems_noSideEffects() {
            CartItem ciA = buildCartItem(alice, productA, 2);
            CartItem ciB = buildCartItem(alice, productB, 1);
            when(cartItemRepository.findByUserId(1)).thenReturn(List.of(ciA, ciB));

            CartSummary s = service.getCartSummary(1);

            assertEquals(3, s.getItemCount());
            assertEquals(400.0, s.getSubtotal(), 0.001);
            verify(cartItemRepository, never()).deleteById(any());
            verify(cartItemRepository, never()).update(any());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // addItem()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("addItem()")
    class AddItem {

        @Test
        @DisplayName("saves new CartItem with qty=1 when product not yet in cart")
        void newItem_savedWithQty1() {
            when(productRepository.findById(10)).thenReturn(productA);
            when(cartItemRepository.findById(new CartItemId(1, 10))).thenReturn(null);
            when(userRepository.findById(1)).thenReturn(alice);
            ArgumentCaptor<CartItem> captor = ArgumentCaptor.forClass(CartItem.class);

            service.addItem(1, 10);

            verify(cartItemRepository).save(captor.capture());
            assertEquals(1, captor.getValue().getQuantity());
            assertEquals(alice, captor.getValue().getUser());
            assertEquals(productA, captor.getValue().getProduct());
        }

        @Test
        @DisplayName("increments quantity when product already in cart and stock allows")
        void existingItem_incrementsQty() {
            CartItem existing = buildCartItem(alice, productA, 2);
            when(productRepository.findById(10)).thenReturn(productA);
            when(cartItemRepository.findById(new CartItemId(1, 10))).thenReturn(existing);

            service.addItem(1, 10);

            verify(cartItemRepository).update(existing);
            assertEquals(3, existing.getQuantity());
        }

        @Test
        @DisplayName("throws IllegalStateException when qty already equals stock (existing item)")
        void atStockLimit_existingItem_throws() {
            CartItem existing = buildCartItem(alice, productA, 5);  // qty == stock
            when(productRepository.findById(10)).thenReturn(productA);
            when(cartItemRepository.findById(new CartItemId(1, 10))).thenReturn(existing);

            IllegalStateException ex = assertThrows(IllegalStateException.class,
                    () -> service.addItem(1, 10));
            assertTrue(ex.getMessage().contains("5"));
        }

        @Test
        @DisplayName("throws IllegalStateException when stock is 0 (new item)")
        void zeroStock_newItem_throws() {
            productA.setStockQuantity(0);
            when(productRepository.findById(10)).thenReturn(productA);
            when(cartItemRepository.findById(new CartItemId(1, 10))).thenReturn(null);

            assertThrows(IllegalStateException.class, () -> service.addItem(1, 10));
        }

        @Test
        @DisplayName("throws IllegalArgumentException when product does not exist")
        void productNotFound_throws() {
            when(productRepository.findById(999)).thenReturn(null);

            assertThrows(IllegalArgumentException.class, () -> service.addItem(1, 999));
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // increaseQuantity()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("increaseQuantity()")
    class IncreaseQuantity {

        @Test
        @DisplayName("increments qty when below stock limit")
        void belowLimit_increments() {
            CartItem ci = buildCartItem(alice, productA, 2);
            when(cartItemRepository.findById(new CartItemId(1, 10))).thenReturn(ci);

            service.increaseQuantity(1, 10);

            assertEquals(3, ci.getQuantity());
            verify(cartItemRepository).update(ci);
        }

        @Test
        @DisplayName("throws IllegalStateException when qty already at stock limit")
        void atLimit_throws() {
            CartItem ci = buildCartItem(alice, productA, 5);
            when(cartItemRepository.findById(new CartItemId(1, 10))).thenReturn(ci);

            assertThrows(IllegalStateException.class, () -> service.increaseQuantity(1, 10));
            verify(cartItemRepository, never()).update(any());
        }

        @Test
        @DisplayName("throws IllegalArgumentException when cart item not found")
        void notFound_throws() {
            when(cartItemRepository.findById(new CartItemId(1, 10))).thenReturn(null);

            assertThrows(IllegalArgumentException.class, () -> service.increaseQuantity(1, 10));
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // decreaseQuantity()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("decreaseQuantity()")
    class DecreaseQuantity {

        @Test
        @DisplayName("decrements qty when qty > 1")
        void above1_decrements() {
            CartItem ci = buildCartItem(alice, productA, 3);
            when(cartItemRepository.findById(new CartItemId(1, 10))).thenReturn(ci);

            service.decreaseQuantity(1, 10);

            assertEquals(2, ci.getQuantity());
            verify(cartItemRepository).update(ci);
            verify(cartItemRepository, never()).deleteById(any());
        }

        @Test
        @DisplayName("deletes item when qty == 1")
        void qtyIsOne_deletesItem() {
            CartItem ci = buildCartItem(alice, productA, 1);
            CartItemId key = ci.getId();
            when(cartItemRepository.findById(key)).thenReturn(ci);

            service.decreaseQuantity(1, 10);

            verify(cartItemRepository).deleteById(key);
            verify(cartItemRepository, never()).update(any());
        }

        @Test
        @DisplayName("throws IllegalArgumentException when item not in cart")
        void notFound_throws() {
            when(cartItemRepository.findById(new CartItemId(1, 10))).thenReturn(null);

            assertThrows(IllegalArgumentException.class, () -> service.decreaseQuantity(1, 10));
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // removeItem() / clearCart()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("removeItem()")
    class RemoveItem {

        @Test
        @DisplayName("calls deleteById with the composite key")
        void deletesCorrectKey() {
            service.removeItem(1, 10);
            verify(cartItemRepository).deleteById(new CartItemId(1, 10));
        }
    }

    @Nested
    @DisplayName("clearCart()")
    class ClearCart {

        @Test
        @DisplayName("delegates to cartItemRepository.clearCartByUserId()")
        void delegatesToRepository() {
            service.clearCart(1);
            verify(cartItemRepository).clearCartByUserId(1);
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // getCartCount()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("getCartCount()")
    class GetCartCount {

        @Test
        @DisplayName("returns 0 when cart is empty")
        void emptyCart_returnsZero() {
            when(cartItemRepository.findByUserId(1)).thenReturn(List.of());
            assertEquals(0, service.getCartCount(1));
        }

        @Test
        @DisplayName("returns sum of all item quantities")
        void sumOfQuantities() {
            CartItem ci1 = buildCartItem(alice, productA, 3);
            CartItem ci2 = buildCartItem(alice, productB, 2);
            when(cartItemRepository.findByUserId(1)).thenReturn(List.of(ci1, ci2));

            assertEquals(5, service.getCartCount(1));
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // syncAndGetSessionCartSummary()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("syncAndGetSessionCartSummary()")
    class SyncSessionCart {

        @Test
        @DisplayName("null session cart returns all-zero summary, no DB calls")
        void nullCart_zeroSummary() {
            CartSummary s = service.syncAndGetSessionCartSummary(null);

            assertEquals(0, s.getItemCount());
            assertEquals(0.0, s.getTotal(), 0.001);
            verify(productRepository, never()).findById(any());
        }

        @Test
        @DisplayName("empty session cart returns all-zero summary")
        void emptyCart_zeroSummary() {
            CartSummary s = service.syncAndGetSessionCartSummary(new HashMap<>());
            assertEquals(0, s.getItemCount());
        }

        @Test
        @DisplayName("returns correct summary for a valid session cart")
        void validCart_correctSummary() {
            when(productRepository.findById(10)).thenReturn(productA);
            Map<Integer, Integer> cart = new HashMap<>(Map.of(10, 2));

            CartSummary s = service.syncAndGetSessionCartSummary(cart);

            assertEquals(2, s.getItemCount());
            assertEquals(200.0, s.getSubtotal(), 0.001);
        }

        @Test
        @DisplayName("evicts out-of-stock products from session map")
        void outOfStock_evictedFromMap() {
            productA.setStockQuantity(0);
            when(productRepository.findById(10)).thenReturn(productA);
            Map<Integer, Integer> cart = new HashMap<>(Map.of(10, 2));

            CartSummary s = service.syncAndGetSessionCartSummary(cart);

            assertFalse(cart.containsKey(10));
            assertEquals(0, s.getItemCount());
        }

        @Test
        @DisplayName("caps quantity and updates the session map when requested qty > stock")
        void overStock_capsQuantityInMap() {
            productA.setStockQuantity(3);
            when(productRepository.findById(10)).thenReturn(productA);
            Map<Integer, Integer> cart = new HashMap<>(Map.of(10, 5));

            CartSummary s = service.syncAndGetSessionCartSummary(cart);

            assertEquals(3, (int) cart.get(10));
            assertEquals(3, s.getItemCount());
        }

        @Test
        @DisplayName("silently skips products that no longer exist in the DB")
        void nonExistentProduct_skipped() {
            when(productRepository.findById(999)).thenReturn(null);
            Map<Integer, Integer> cart = new HashMap<>(Map.of(999, 1));

            CartSummary s = service.syncAndGetSessionCartSummary(cart);

            assertEquals(0, s.getItemCount());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // replaceUserCartWithSession()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("replaceUserCartWithSession()")
    class ReplaceCartWithSession {

        @Test
        @DisplayName("clears DB cart then saves each session item")
        void replacesCartWithSessionItems() {
            when(userRepository.findById(1)).thenReturn(alice);
            when(productRepository.findById(10)).thenReturn(productA);
            ArgumentCaptor<CartItem> captor = ArgumentCaptor.forClass(CartItem.class);

            service.replaceUserCartWithSession(1, Map.of(10, 2));

            verify(cartItemRepository).clearCartByUserId(1);
            verify(cartItemRepository).save(captor.capture());
            assertEquals(2, captor.getValue().getQuantity());
            assertEquals(productA, captor.getValue().getProduct());
        }

        @Test
        @DisplayName("null session: only clears, no saves")
        void nullSession_onlyClears() {
            service.replaceUserCartWithSession(1, null);

            verify(cartItemRepository).clearCartByUserId(1);
            verify(cartItemRepository, never()).save(any());
        }

        @Test
        @DisplayName("empty session: only clears, no saves")
        void emptySession_onlyClears() {
            service.replaceUserCartWithSession(1, new HashMap<>());

            verify(cartItemRepository).clearCartByUserId(1);
            verify(cartItemRepository, never()).save(any());
        }

        @Test
        @DisplayName("caps saved quantity to available stock")
        void overStock_savesWithCappedQty() {
            productA.setStockQuantity(3);
            when(userRepository.findById(1)).thenReturn(alice);
            when(productRepository.findById(10)).thenReturn(productA);
            ArgumentCaptor<CartItem> captor = ArgumentCaptor.forClass(CartItem.class);

            service.replaceUserCartWithSession(1, Map.of(10, 10));

            verify(cartItemRepository).save(captor.capture());
            assertEquals(3, captor.getValue().getQuantity());
        }

        @Test
        @DisplayName("skips products with null stock")
        void nullStock_skipped() {
            productA.setStockQuantity(null);
            when(userRepository.findById(1)).thenReturn(alice);
            when(productRepository.findById(10)).thenReturn(productA);

            service.replaceUserCartWithSession(1, Map.of(10, 1));

            verify(cartItemRepository, never()).save(any());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // Session-only cart operations
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("addSessionItem()")
    class AddSessionItem {

        @Test
        @DisplayName("puts productId with qty=1 when not yet in session")
        void newProduct_addsWithQty1() {
            when(productRepository.findById(10)).thenReturn(productA);
            Map<Integer, Integer> cart = new HashMap<>();

            service.addSessionItem(cart, 10);

            assertEquals(1, cart.get(10));
        }

        @Test
        @DisplayName("increments when product already in session")
        void existingProduct_increments() {
            when(productRepository.findById(10)).thenReturn(productA);
            Map<Integer, Integer> cart = new HashMap<>(Map.of(10, 2));

            service.addSessionItem(cart, 10);

            assertEquals(3, cart.get(10));
        }

        @Test
        @DisplayName("throws when qty would exceed stock")
        void atStockLimit_throws() {
            when(productRepository.findById(10)).thenReturn(productA);
            Map<Integer, Integer> cart = new HashMap<>(Map.of(10, 5));

            IllegalStateException ex = assertThrows(IllegalStateException.class,
                    () -> service.addSessionItem(cart, 10));
            assertTrue(ex.getMessage().contains("5"));
        }

        @Test
        @DisplayName("throws when product does not exist")
        void productNotFound_throws() {
            when(productRepository.findById(999)).thenReturn(null);

            assertThrows(IllegalArgumentException.class,
                    () -> service.addSessionItem(new HashMap<>(), 999));
        }
    }

    @Nested
    @DisplayName("increaseSessionQuantity()")
    class IncreaseSessionQuantity {

        @Test
        @DisplayName("delegates to addSessionItem — same stock-limit behaviour")
        void sameAsAddSessionItem() {
            when(productRepository.findById(10)).thenReturn(productA);
            Map<Integer, Integer> cart = new HashMap<>(Map.of(10, 1));

            service.increaseSessionQuantity(cart, 10);

            assertEquals(2, cart.get(10));
        }
    }

    @Nested
    @DisplayName("decreaseSessionQuantity()")
    class DecreaseSessionQuantity {

        @Test
        @DisplayName("decrements qty when > 1")
        void above1_decrements() {
            Map<Integer, Integer> cart = new HashMap<>(Map.of(10, 3));

            service.decreaseSessionQuantity(cart, 10);

            assertEquals(2, cart.get(10));
        }

        @Test
        @DisplayName("removes product when qty reaches 0")
        void reachesZero_removedFromMap() {
            Map<Integer, Integer> cart = new HashMap<>(Map.of(10, 1));

            service.decreaseSessionQuantity(cart, 10);

            assertFalse(cart.containsKey(10));
        }

        @Test
        @DisplayName("gracefully removes absent product (default 0 → -1 → evicted)")
        void absentProduct_gracefullyEvicted() {
            Map<Integer, Integer> cart = new HashMap<>();

            assertDoesNotThrow(() -> service.decreaseSessionQuantity(cart, 10));
            assertFalse(cart.containsKey(10));
        }
    }
}