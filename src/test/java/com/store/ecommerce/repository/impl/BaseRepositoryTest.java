package com.store.ecommerce.repository.impl;

import com.store.ecommerce.entity.*;
import com.store.ecommerce.entity.enums.OrderStatus;
import com.store.ecommerce.entity.enums.UserRole;
import com.store.ecommerce.persistence.ThreadLocalEntityManagerContext;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import java.math.BigDecimal;
import java.time.Instant;

public abstract class BaseRepositoryTest {


    protected static EntityManagerFactory emf;

    @BeforeAll
    static void setUpFactory() {
        emf = Persistence.createEntityManagerFactory("test-pu");
    }

    @AfterAll
    static void tearDownFactory() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }


    protected EntityManager em;
    protected ThreadLocalEntityManagerContext context;

    @BeforeEach
    void openTransaction() {
        em = emf.createEntityManager();
        ThreadLocalEntityManagerContext.bind(em);
        context = new ThreadLocalEntityManagerContext();
        em.getTransaction().begin();
    }

    @AfterEach
    void rollbackAndClose() {
        try {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
        } finally {
            ThreadLocalEntityManagerContext.unbind();
            if (em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * Builds a transient {@link User}.
     */
    protected User buildUser(String firstName, String lastName,
                             String email, UserRole role) {
        User u = new User();
        u.setFirstName(firstName);
        u.setLastName(lastName);
        u.setEmail(email);
        u.setPasswordHash("hash_" + email);
        u.setAddress("123 Test St");
        u.setPhone("555-0000");
        u.setRole(role);
        return u;
    }

    protected Category buildCategory(String name) {
        Category c = new Category();
        c.setName(name);
        c.setDescription("Description for " + name);
        return c;
    }

    protected Product buildProduct(String name, BigDecimal price,
                                   int stock, Category category) {
        Product p = new Product();
        p.setName(name);
        p.setPrice(price);
        p.setStockQuantity(stock);
        p.setCategory(category);
        p.setDescription("Desc: " + name);
        p.setCreatedAt(Instant.now());
        return p;
    }

    /**
     * Builds an {@link Order} with one {@link OrderItem} attached,
     * so JOIN FETCH queries that do an inner join on order_items include it.
     */
    protected Order buildOrderWithItem(User user, Product product,
                                       int qty, BigDecimal unitPrice,
                                       OrderStatus status,
                                       Instant createdAt) {
        Order order = new Order();
        order.setUser(user);
        order.setTotalAmount(unitPrice.multiply(BigDecimal.valueOf(qty)));
        order.setStatus(status);
        order.setCreatedAt(createdAt);

        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setQuantity(qty);
        item.setPriceAtPurchase(unitPrice);
        order.addOrderItem(item);

        return order;
    }

    protected CartItem buildCartItem(User user, Product product, int quantity) {
        // user and product must already be persisted so their IDs are populated
        CartItem ci = new CartItem();
        ci.setId(new CartItemId(user.getUserId(), product.getId()));
        ci.setUser(user);
        ci.setProduct(product);
        ci.setQuantity(quantity);
        return ci;
    }

    // ── Convenience persist + flush helpers ─────────────────────────────────

    protected <T> T persist(T entity) {
        em.persist(entity);
        return entity;
    }

    /**
     * Persists all entities and flushes once so that subsequent JPQL queries
     * in the same session see the data without relying on AUTO-flush order.
     */
    @SafeVarargs
    protected final <T> void persistAll(T... entities) {
        for (T e : entities) {
            em.persist(e);
        }
        em.flush();
    }
}