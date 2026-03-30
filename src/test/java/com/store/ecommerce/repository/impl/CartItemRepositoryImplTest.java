package com.store.ecommerce.repository.impl;

import com.store.ecommerce.entity.CartItem;
import com.store.ecommerce.entity.CartItemId;
import com.store.ecommerce.entity.Product;
import com.store.ecommerce.entity.User;
import com.store.ecommerce.entity.enums.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CartItemRepositoryImpl")
public class CartItemRepositoryImplTest extends BaseRepositoryTest {

    private User alice;
    private User bob;
    private Product sunglassA;
    private Product sunglassB;

    private CartItemRepositoryImpl repo() {
        return new CartItemRepositoryImpl(context);
    }

    @BeforeEach
    void setUpUsersAndProducts() {
        alice = buildUser("Alice", "A", "alice@cart.com", UserRole.CUSTOMER);
        bob = buildUser("Bob", "B", "bob@cart.com", UserRole.CUSTOMER);
        sunglassA = buildProduct("Model-A", new BigDecimal("50.00"), 10, null);
        sunglassB = buildProduct("Model-B", new BigDecimal("80.00"), 5, null);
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
        @DisplayName("persists cart item with composite key and returns the entity")
        void persistsWithCompositeKey() {
            CartItem item = buildCartItem(alice, sunglassA, 2);
            CartItem saved = repo().save(item);
            em.flush();

            assertNotNull(saved.getId());
            assertEquals(alice.getUserId(), saved.getId().getUserId());
            assertEquals(sunglassA.getId(), saved.getId().getProductId());
        }

        @Test
        @DisplayName("cart item is retrievable by its composite key after save")
        void retrievableAfterSave() {
            CartItem item = buildCartItem(alice, sunglassA, 3);
            repo().save(item);
            em.flush();
            em.clear();

            CartItemId key = new CartItemId(alice.getUserId(), sunglassA.getId());
            CartItem found = em.find(CartItem.class, key);
            assertNotNull(found);
            assertEquals(3, found.getQuantity());
        }
    }


    @Nested
    @DisplayName("findById()")
    class FindById {

        @Test
        @DisplayName("returns cart item for an existing composite key")
        void existing_returnsItem() {
            CartItem item = buildCartItem(alice, sunglassB, 1);
            persistAll(item);

            CartItemId key = new CartItemId(alice.getUserId(), sunglassB.getId());
            CartItem found = repo().findById(key);

            assertNotNull(found);
            assertEquals(alice.getUserId(), found.getId().getUserId());
            assertEquals(sunglassB.getId(), found.getId().getProductId());
            assertEquals(1, found.getQuantity());
        }

        @Test
        @DisplayName("returns null when the composite key does not exist")
        void nonExistent_returnsNull() {
            CartItemId key = new CartItemId(Integer.MAX_VALUE, Integer.MAX_VALUE);
            assertNull(repo().findById(key));
        }

        @Test
        @DisplayName("returns null when only part of the composite key matches")
        void partialKeyMatch_returnsNull() {
            persistAll(buildCartItem(alice, sunglassA, 1));

            CartItemId key = new CartItemId(alice.getUserId(), sunglassB.getId());
            assertNull(repo().findById(key));
        }
    }


    @Nested
    @DisplayName("deleteById()")
    class DeleteById {

        @Test
        @DisplayName("returns true and removes the item when key exists")
        void existing_deletesAndReturnsTrue() {
            CartItem item = buildCartItem(alice, sunglassA, 2);
            persistAll(item);
            CartItemId key = item.getId();

            boolean result = repo().deleteById(key);

            assertTrue(result);
            em.flush();
            assertNull(em.find(CartItem.class, key));
        }

        @Test
        @DisplayName("returns false when key does not exist")
        void nonExistent_returnsFalse() {
            CartItemId key = new CartItemId(Integer.MAX_VALUE, Integer.MAX_VALUE);
            assertFalse(repo().deleteById(key));
        }

        @Test
        @DisplayName("only deletes the targeted item; other cart items are unaffected")
        void onlyTargetedItemDeleted() {
            persistAll(
                    buildCartItem(alice, sunglassA, 1),
                    buildCartItem(alice, sunglassB, 1)
            );

            CartItemId keyA = new CartItemId(alice.getUserId(), sunglassA.getId());
            repo().deleteById(keyA);
            em.flush();

            assertNull(em.find(CartItem.class, keyA));
            CartItemId keyB = new CartItemId(alice.getUserId(), sunglassB.getId());
            assertNotNull(em.find(CartItem.class, keyB));
        }
    }


    @Nested
    @DisplayName("update()")
    class Update {

        @Test
        @DisplayName("merges quantity change to an existing cart item")
        void updatesQuantity() {
            CartItem item = buildCartItem(alice, sunglassA, 1);
            persistAll(item);
            em.clear();

            item.setQuantity(5);
            repo().update(item);
            em.flush();
            em.clear();

            CartItemId key = new CartItemId(alice.getUserId(), sunglassA.getId());
            CartItem reloaded = em.find(CartItem.class, key);
            assertEquals(5, reloaded.getQuantity());
        }
    }

    @Nested
    @DisplayName("findByUserId()")
    class FindByUserId {

        @Test
        @DisplayName("returns all items for the given user")
        void existingUser_returnsTheirItems() {
            persistAll(
                    buildCartItem(alice, sunglassA, 2),
                    buildCartItem(alice, sunglassB, 1)
            );

            List<CartItem> result = repo().findByUserId(alice.getUserId());

            assertEquals(2, result.size());
            assertTrue(result.stream()
                    .allMatch(ci -> ci.getId().getUserId().equals(alice.getUserId())));
        }

        @Test
        @DisplayName("returns empty list when user has no cart items")
        void noItems_returnsEmpty() {
            assertTrue(repo().findByUserId(alice.getUserId()).isEmpty());
        }

        @Test
        @DisplayName("returns empty list for a user ID that does not exist")
        void nonExistentUser_returnsEmpty() {
            assertTrue(repo().findByUserId(Integer.MAX_VALUE).isEmpty());
        }

        @Test
        @DisplayName("returns only the queried user's items, not other users'")
        void multipleUsers_returnsOnlySpecifiedUser() {
            persistAll(
                    buildCartItem(alice, sunglassA, 3),
                    buildCartItem(bob, sunglassA, 1),
                    buildCartItem(bob, sunglassB, 2)
            );

            List<CartItem> aliceItems = repo().findByUserId(alice.getUserId());
            List<CartItem> bobItems = repo().findByUserId(bob.getUserId());

            assertEquals(1, aliceItems.size());
            assertEquals(2, bobItems.size());
        }

        @Test
        @DisplayName("returns correct quantity for each item")
        void quantitiesAreCorrect() {
            persistAll(
                    buildCartItem(alice, sunglassA, 4),
                    buildCartItem(alice, sunglassB, 7)
            );

            List<CartItem> items = repo().findByUserId(alice.getUserId());
            int totalQuantity = items.stream().mapToInt(CartItem::getQuantity).sum();
            assertEquals(11, totalQuantity);
        }
    }


    @Nested
    @DisplayName("clearCartByUserId()")
    class ClearCartByUserId {

        @Test
        @DisplayName("removes all cart items for the given user")
        void removesAllUserItems() {
            persistAll(
                    buildCartItem(alice, sunglassA, 2),
                    buildCartItem(alice, sunglassB, 1)
            );
            // Flush so items are in DB before the bulk DELETE runs
            em.flush();

            repo().clearCartByUserId(alice.getUserId());
            em.flush();
            // Clear the L1 cache so the follow-up query hits the DB
            em.clear();

            assertTrue(repo().findByUserId(alice.getUserId()).isEmpty());
        }

        @Test
        @DisplayName("does not remove other users' cart items")
        void otherUsersItemsUnaffected() {
            persistAll(
                    buildCartItem(alice, sunglassA, 1),
                    buildCartItem(bob, sunglassB, 3)
            );
            em.flush();

            repo().clearCartByUserId(alice.getUserId());
            em.flush();
            em.clear();

            assertTrue(repo().findByUserId(alice.getUserId()).isEmpty(),
                    "Alice's cart should be empty");
            assertEquals(1, repo().findByUserId(bob.getUserId()).size(),
                    "Bob's cart should be untouched");
        }

        @Test
        @DisplayName("no exception is thrown when cart is already empty")
        void emptyCart_noException() {
            assertDoesNotThrow(() -> {
                repo().clearCartByUserId(alice.getUserId());
                em.flush();
            });
        }

        @Test
        @DisplayName("no exception and no side-effect for a non-existent user ID")
        void nonExistentUser_noExceptionOrSideEffect() {
            persistAll(buildCartItem(alice, sunglassA, 1));
            em.flush();

            assertDoesNotThrow(() -> {
                repo().clearCartByUserId(Integer.MAX_VALUE);
                em.flush();
                em.clear();
            });

            // Alice's item must still be there
            assertEquals(1, repo().findByUserId(alice.getUserId()).size());
        }
    }
}