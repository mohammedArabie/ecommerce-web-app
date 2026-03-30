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
        return transactionManager.execute(() -> {
            List<CartItem> items = cartItemRepository.findByUserId(userId);

            List<CartItem> validItems = new ArrayList<>();
            for (CartItem item : items) {
                Product product = item.getProduct();
                Integer stock = product.getStockQuantity();
                int currentQty = item.getQuantity();

                if (stock == null || stock <= 0) {
                    cartItemRepository.deleteById(item.getId());
                } else if (currentQty > stock) {
                    item.setQuantity(stock);
                    cartItemRepository.update(item);
                    validItems.add(item);
                } else {
                    validItems.add(item);
                }
            }

            List<CartItemDto> dtos = validItems.stream().map(this::toDTO).toList();

            int itemCount = dtos.stream().mapToInt(CartItemDto::getQuantity).sum();
            double subtotal = dtos.stream().mapToDouble(d -> d.getPrice().doubleValue() * d.getQuantity()).sum();
            double shipping = (itemCount == 0 || subtotal >= FREE_SHIPPING_MIN) ? 0 : SHIPPING_FEE;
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
                Integer stock = product.getStockQuantity();
                if (stock == null || stock <= 0) {
                    throw new IllegalStateException(
                            stock == null ? "Product unavailable" : "Only " + stock + " in stock"
                    );
                }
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

            Integer stock = item.getProduct().getStockQuantity();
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
    public CartSummary syncAndGetSessionCartSummary(Map<Integer, Integer> sessionCart) {
        return transactionManager.execute(() -> {
            if (sessionCart == null || sessionCart.isEmpty()) {
                return new CartSummary(List.of(), 0, 0.0, 0.0, 0.0, 0.0);
            }

            List<CartItemDto> dtos = new ArrayList<>();
            List<Integer> itemsToRemove = new ArrayList<>();

            for (Map.Entry<Integer, Integer> entry : sessionCart.entrySet()) {
                Product p = productRepository.findById(entry.getKey());
                if (p != null) {
                    Integer stock = p.getStockQuantity();
                    int requestedQty = entry.getValue();

                    if (stock == null || stock <= 0) {
                        itemsToRemove.add(entry.getKey());
                    } else {
                        int actualQty = Math.min(requestedQty, stock);

                        if (actualQty != requestedQty) {
                            sessionCart.put(entry.getKey(), actualQty);
                        }

                        dtos.add(new CartItemDto(
                                p.getId(), p.getName(), p.getCategory().getName(),
                                p.getPrice(), actualQty, p.getImageUrl()
                        ));
                    }
                }
            }

            for (Integer productId : itemsToRemove) {
                sessionCart.remove(productId);
            }

            int itemCount = dtos.stream().mapToInt(CartItemDto::getQuantity).sum();
            double subtotal = dtos.stream().mapToDouble(d -> d.getPrice().doubleValue() * d.getQuantity()).sum();
            double shipping = (itemCount == 0 || subtotal >= FREE_SHIPPING_MIN) ? 0 : SHIPPING_FEE;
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
                User user = userRepository.findById(userId);

                for (Map.Entry<Integer, Integer> entry : sessionCart.entrySet()) {
                    Product product = productRepository.findById(entry.getKey());

                    if (product != null) {
                        Integer stock = product.getStockQuantity();
                        int requestedQty = entry.getValue();
                        int actualQty = (stock != null && requestedQty > stock) ? stock : requestedQty;

                        if (stock == null || actualQty <= 0) continue;

                        CartItem cartItem = new CartItem();
                        cartItem.setId(new CartItemId(userId, entry.getKey()));
                        cartItem.setUser(user);
                        cartItem.setProduct(product);
                        cartItem.setQuantity(actualQty);
                        cartItemRepository.save(cartItem);
                    }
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
        Integer stock = getProductStock(productId);
        int currentQty = sessionCart.getOrDefault(productId, 0);

        if (stock == null || currentQty >= stock) {
            throw new IllegalStateException(
                    stock == null ? "Product unavailable" : "Only " + stock + " in stock"
            );
        }
        sessionCart.put(productId, currentQty + 1);
    }

    @Override
    public void increaseSessionQuantity(Map<Integer, Integer> sessionCart, Integer productId) {
        addSessionItem(sessionCart, productId);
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