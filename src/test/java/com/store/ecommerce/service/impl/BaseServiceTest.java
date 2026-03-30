package com.store.ecommerce.service.impl;

import com.store.ecommerce.entity.*;
import com.store.ecommerce.entity.enums.OrderStatus;
import com.store.ecommerce.entity.enums.UserRole;
import com.store.ecommerce.persistence.transaction.TransactionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mindrot.jbcrypt.BCrypt;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.function.Supplier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;

/**
 * Shared setup for all service unit tests.
 *
 * <h3>TransactionManager stubbing strategy</h3>
 * The three TM methods each receive a lambda. Rather than spinning up a real
 * {@code JpaTransactionManager} (which needs an EntityManagerFactory), we mock
 * the {@code TransactionManager} interface and configure each overload to simply
 * <em>invoke</em> the lambda it receives inline.  This lets every service run
 * exactly as written while all persistence calls are intercepted by mocked repos.
 *
 * <pre>
 *  execute(Runnable)      → runnable.run(),   returns null
 *  execute(Supplier&lt;T&gt;)  → supplier.get(),   returns T
 *  executeReadOnly(…)     → supplier.get(),   returns T  (no-tx path)
 * </pre>
 *
 * <h3>Required test-scope dependencies</h3>
 * <pre>
 *   org.junit.jupiter:junit-jupiter         5.10+
 *   org.mockito:mockito-core                5.x
 *   org.mockito:mockito-junit-jupiter       5.x
 *   org.mindrot:jbcrypt                     0.4  (already in main scope)
 * </pre>
 */
@ExtendWith(MockitoExtension.class)
public abstract class BaseServiceTest {

    // ── BCrypt fixtures (computed once; reused by every password test) ───────
    protected static final String RAW_PASSWORD = "testPass123!";
    protected static final String HASHED_PASSWORD = BCrypt.hashpw(RAW_PASSWORD, BCrypt.gensalt());

    @Mock(lenient = true)
    protected TransactionManager transactionManager;

    @BeforeEach
    void stubTransactionManager() {
        // execute(Runnable) — void variant; needs doAnswer
        doAnswer(inv -> {
            inv.getArgument(0, Runnable.class).run();
            return null;
        }).when(transactionManager).execute(any(Runnable.class));

        // execute(Supplier<T>) — returns T
        doAnswer(inv -> inv.getArgument(0, Supplier.class).get())
                .when(transactionManager).execute(any(Supplier.class));

        // executeReadOnly(Supplier<T>) — returns T
        doAnswer(inv -> inv.getArgument(0, Supplier.class).get())
                .when(transactionManager).executeReadOnly(any(Supplier.class));
    }

    // ── Entity builders ──────────────────────────────────────────────────────

    protected User buildUser(Integer id, String firstName, String email, UserRole role) {
        User u = new User();
        u.setUserId(id);
        u.setFirstName(firstName);
        u.setLastName("Last");
        u.setEmail(email);
        u.setPasswordHash(HASHED_PASSWORD);
        u.setAddress("42 Test Rd");
        u.setPhone("555-0000");
        u.setRole(role);
        u.setOrders(new ArrayList<>());
        return u;
    }

    protected User buildUserWithPassword(Integer id, String email, String rawPassword) {
        User user = buildUser(id, "First", email, UserRole.CUSTOMER);
        user.setPasswordHash(BCrypt.hashpw(rawPassword, BCrypt.gensalt()));
        return user;
    }

    protected Category buildCategory(Integer id, String name) {
        Category c = new Category();
        c.setId(id);
        c.setName(name);
        c.setDescription("Desc " + name);
        return c;
    }

    protected Product buildProduct(Integer id, String name, BigDecimal price,
                                   int stock, Category category) {
        Product p = new Product();
        p.setId(id);
        p.setName(name);
        p.setPrice(price);
        p.setStockQuantity(stock);
        p.setCategory(category);
        p.setDescription("Desc " + name);
        p.setImageUrl("img/" + id + ".jpg");
        return p;
    }

    protected CartItem buildCartItem(User user, Product product, int qty) {
        CartItem ci = new CartItem();
        ci.setId(new CartItemId(user.getUserId(), product.getId()));
        ci.setUser(user);
        ci.setProduct(product);
        ci.setQuantity(qty);
        return ci;
    }

    /**
     * Builds an Order with one OrderItem already attached (mirrors JOIN FETCH results).
     */
    protected Order buildOrderWithItem(Integer orderId, User user, Product product,
                                       int qty, BigDecimal unitPrice, OrderStatus status) {
        Order order = new Order();
        order.setId(orderId);
        order.setUser(user);
        order.setTotalAmount(unitPrice.multiply(BigDecimal.valueOf(qty)));
        order.setStatus(status);
        order.setCreatedAt(Instant.now());

        OrderItem item = new OrderItem();
        item.setId(orderId * 10);
        item.setProduct(product);
        item.setQuantity(qty);
        item.setPriceAtPurchase(unitPrice);
        order.addOrderItem(item);
        return order;
    }

    protected static BigDecimal bd(String val) {
        return new BigDecimal(val);
    }
}