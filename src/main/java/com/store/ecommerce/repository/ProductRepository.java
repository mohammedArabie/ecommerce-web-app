package com.store.ecommerce.repository;

import com.store.ecommerce.entity.Product;

import java.math.BigDecimal;
import java.util.List;

public interface ProductRepository extends FullRepository<Product, Integer> {
    List<Product> findByCategory(Integer categoryId);

    List<Product> findByNameContaining(String name);

    List<Product> findByPriceBetween(Double minPrice, Double maxPrice);

    List<Product> findByAvailable(Boolean available);

    List<Product> findAllOrderByPrice(boolean ascending);

    BigDecimal findMaxPrice();

    List<Product> findByBenchmarkTrue();
}
