package com.store.ecommerce.service.impl;

import com.store.ecommerce.dto.CartItemDto;
import com.store.ecommerce.dto.CartSummary;
import com.store.ecommerce.entity.CartItem;
import com.store.ecommerce.entity.CartItemId;
import com.store.ecommerce.entity.Product;
import com.store.ecommerce.entity.User;
import com.store.ecommerce.persistence.transaction.TransactionManager;
import com.store.ecommerce.repository.CartItemRepository;
import com.store.ecommerce.repository.ProductRepository;
import com.store.ecommerce.repository.UserRepository;
import com.store.ecommerce.service.CartService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CartServiceImpl implements CartService {

    private static final double TAX_RATE = 0.08;
    private static final double SHIPPING_FEE = 9.99;
    private static final double FREE_SHIPPING_MIN = 1000.0;

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final TransactionManager transactionManager;


    public CartServiceImpl(CartItemRepository cartItemRepository,
                           ProductRepository productRepository, UserRepository userRepository,
                           TransactionManager transactionManager) {
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.transactionManager = transactionManager;
    }

    @Override
    public CartSummary getCartSummary(Integer userId) {
        return transactionManager.executeReadOnly(() -> {
            List<CartItem> items = cartItemRepository.findByUserId(userId);
            List<CartItemDto> dtos = items.stream().map(this::toDTO).toList();

            int itemCount = dtos.stream().mapToInt(CartItemDto::getQuantity).sum();
            double subtotal = dtos.stream().mapToDouble(d -> d.getPrice().doubleValue() * d.getQuantity()).sum();
            double shipping = subtotal >= FREE_SHIPPING_MIN ? 0 : SHIPPING_FEE;
            double tax = subtotal * TAX_RATE;
            double total = subtotal + shipping + tax;

            return new CartSummary(dtos, itemCount, subtotal, shipping, tax, total);
        });
    }

    @Override
    public void addItem(Integer userId, Integer productId) {
        transactionManager.execute(() -> {
            Product product = productRepository.findById(productId);
            if (product == null) throw new IllegalArgumentException("Product not found");

            CartItemId id = new CartItemId(userId, productId);
            CartItem cartItem = cartItemRepository.findById(id);

            if (cartItem != null) {
                Integer stock = product.getStockQuantity();
                if (stock == null || cartItem.getQuantity() >= stock) {
                    throw new IllegalStateException(
                            stock == null ? "Product unavailable" : "Only " + stock + " in stock"
                    );
                }
                cartItem.setQuantity(cartItem.getQuantity() + 1);
                cartItemRepository.update(cartItem);
            } else {
                User user = userRepository.findById(userId);
                cartItem = new CartItem();
                cartItem.setId(id);
                cartItem.setUser(user);
                cartItem.setProduct(product);
                cartItem.setQuantity(1);
                cartItemRepository.save(cartItem);
            }
        });
    }

    @Override
    public void increaseQuantity(Integer userId, Integer productId) {
        transactionManager.execute(() -> {
            CartItemId id = new CartItemId(userId, productId);
            CartItem item = cartItemRepository.findById(id);
            if (item == null) throw new IllegalArgumentException("Cart item not found");

            Integer stock = productRepository.findById(productId).getStockQuantity();
            System.out.println("DEBUG stock check: qty=" + item.getQuantity() + " stock=" + stock);
            if (stock == null || item.getQuantity() >= stock) {
                throw new IllegalStateException(
                        stock == null ? "Product stock unavailable" : "Only " + stock + " in stock"
                );
            }

            item.setQuantity(item.getQuantity() + 1);
            cartItemRepository.update(item);
        });
    }

    @Override
    public void decreaseQuantity(Integer userId, Integer productId) {
        transactionManager.execute(() -> {
            CartItemId id = new CartItemId(userId, productId);
            CartItem item = cartItemRepository.findById(id);
            if (item == null) throw new IllegalArgumentException("Cart item not found");

            if (item.getQuantity() <= 1) {
                cartItemRepository.deleteById(id);
            } else {
                item.setQuantity(item.getQuantity() - 1);
                cartItemRepository.update(item);
            }
        });
    }

    @Override
    public void removeItem(Integer userId, Integer productId) {
        transactionManager.execute(() ->
                cartItemRepository.deleteById(new CartItemId(userId, productId))
        );
    }

    @Override
    public void clearCart(Integer userId) {
        transactionManager.execute(() ->
                cartItemRepository.clearCartByUserId(userId)
        );
    }

    @Override
    public CartSummary getSessionCartSummary(Map<Integer, Integer> sessionCart) {
        return transactionManager.executeReadOnly(() -> {
            if (sessionCart == null || sessionCart.isEmpty()) {
                return new CartSummary(List.of(), 0, 0.0, 0.0, 0.0, 0.0);
            }
            System.out.println("DEBUG: session cart contents = " + sessionCart);

            List<CartItemDto> dtos = new ArrayList<>();
            for (Map.Entry<Integer, Integer> entry : sessionCart.entrySet()) {
                Product p = productRepository.findById(entry.getKey());
                if (p != null) {
                    dtos.add(new CartItemDto(
                            p.getId(), p.getName(), p.getCategory().getName(),
                            p.getPrice(), entry.getValue(), p.getImageUrl()
                    ));
                }
            }

            int itemCount = dtos.stream().mapToInt(CartItemDto::getQuantity).sum();
            double subtotal = dtos.stream().mapToDouble(d -> d.getPrice().doubleValue() * d.getQuantity()).sum();
            double shipping = subtotal >= FREE_SHIPPING_MIN ? 0 : SHIPPING_FEE;
            double tax = subtotal * TAX_RATE;
            double total = subtotal + shipping + tax;

            return new CartSummary(dtos, itemCount, subtotal, shipping, tax, total);
        });
    }

    @Override
    public void replaceUserCartWithSession(Integer userId, Map<Integer, Integer> sessionCart) {
        transactionManager.execute(() -> {
            cartItemRepository.clearCartByUserId(userId);

            if (sessionCart != null && !sessionCart.isEmpty()) {
                for (Map.Entry<Integer, Integer> entry : sessionCart.entrySet()) {
                    User user = userRepository.findById(userId);
                    Product product = productRepository.findById(entry.getKey());

                    CartItem cartItem = new CartItem();
                    cartItem.setId(new CartItemId(userId, entry.getKey()));
                    cartItem.setUser(user);
                    cartItem.setProduct(product);
                    cartItem.setQuantity(entry.getValue());
                    cartItemRepository.save(cartItem);
                }
            }
        });
    }

    private CartItemDto toDTO(CartItem item) {
        Product p = item.getProduct();
        return new CartItemDto(
                p.getId(),
                p.getName(),
                p.getCategory().getName(),
                p.getPrice(),
                item.getQuantity(),
                p.getImageUrl()
        );
    }

    @Override
    public void addSessionItem(Map<Integer, Integer> sessionCart, Integer productId) {
        transactionManager.executeReadOnly(() -> {
            Product product = productRepository.findById(productId);
            if (product == null) throw new IllegalArgumentException("Product not found");

            Integer stock = product.getStockQuantity();
            int currentQty = sessionCart.getOrDefault(productId, 0);

            if (stock == null || currentQty >= stock) {
                throw new IllegalStateException(
                        stock == null ? "Product unavailable" : "Only " + stock + " in stock"
                );
            }
            sessionCart.put(productId, currentQty + 1);
            return null;
        });
    }

    @Override
    public void increaseSessionQuantity(Map<Integer, Integer> sessionCart, Integer productId) {
        transactionManager.executeReadOnly(() -> {
            Product product = productRepository.findById(productId);
            if (product == null) throw new IllegalArgumentException("Product not found");

            Integer stock = product.getStockQuantity();
            int currentQty = sessionCart.getOrDefault(productId, 0);

            if (stock == null || currentQty >= stock) {
                throw new IllegalStateException(
                        stock == null ? "Product unavailable" : "Only " + stock + " in stock"
                );
            }
            sessionCart.put(productId, currentQty + 1);
            return null;
        });
    }

    @Override
    public void decreaseSessionQuantity(Map<Integer, Integer> sessionCart, Integer productId) {
        int qty = sessionCart.getOrDefault(productId, 0) - 1;
        if (qty <= 0) sessionCart.remove(productId);
        else sessionCart.put(productId, qty);
    }

    private Integer getProductStock(Integer productId) {
        return transactionManager.executeReadOnly(() -> {
            Product product = productRepository.findById(productId);
            if (product == null) throw new IllegalArgumentException("Product not found");
            return product.getStockQuantity();
        });
    }

    @Override
    public int getCartCount(Integer userId) {
        return transactionManager.executeReadOnly(() ->
                cartItemRepository.findByUserId(userId)
                        .stream().mapToInt(CartItem::getQuantity).sum()
        );
    }
}