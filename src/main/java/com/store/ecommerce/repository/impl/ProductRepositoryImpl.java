package com.store.ecommerce.repository.impl;

import com.store.ecommerce.entity.Product;
import com.store.ecommerce.persistence.EntityManagerContext;
import com.store.ecommerce.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;

public class ProductRepositoryImpl extends FullRepositoryImpl<Product, Integer> implements ProductRepository {
    public ProductRepositoryImpl(EntityManagerContext entityManagerContext) {
        super(entityManagerContext, Product.class);
    }

    @Override
    public List<Product> findByCategory(Integer categoryId) {
        return em().createQuery(
                        "SELECT p FROM Product p WHERE p.category.id = :categoryId", Product.class)
                .setParameter("categoryId", categoryId)
                .getResultList();
    }

    @Override
    public List<Product> findByNameContaining(String name) {
        return em().createQuery(
                        "SELECT p FROM Product p WHERE p.name LIKE :name", Product.class)
                .setParameter("name", "%" + name + "%")
                .getResultList();
    }

    @Override
    public List<Product> findByPriceBetween(Double minPrice, Double maxPrice) {
        return em().createQuery(
                        "SELECT p FROM Product p WHERE p.price BETWEEN :minPrice AND :maxPrice"
                        , Product.class)
                .setParameter("minPrice", minPrice)
                .setParameter("maxPrice", maxPrice)
                .getResultList();
    }

    @Override
    public List<Product> findByAvailable(Boolean available) {
        final int inStockThreshold = 0;
        String stockCondition = available
                ? "p.stockQuantity > " + inStockThreshold
                : "p.stockQuantity = " + inStockThreshold;

        String jpql = "SELECT p FROM Product p WHERE " + stockCondition;

        return em().createQuery(jpql, Product.class)
                .getResultList();
    }

    @Override
    public List<Product> findAllOrderByPrice(boolean ascending) {
        return em().createQuery(
                        "SELECT p FROM Product p ORDER BY p.price "
                                + (ascending ? "ASC" : "DESC"), Product.class)
                .getResultList();
    }

    @Override
    public BigDecimal findMaxPrice() {
        Object result = em().createQuery(
                        "SELECT MAX(p.price) FROM Product p")
                .getSingleResult();
        return result != null ? (BigDecimal) result : BigDecimal.valueOf(500);
    }

    @Override
    public List<Product> findByBenchmarkTrue() {
        return em().createQuery(
                        "SELECT p FROM Product p WHERE p.benchmark = true", Product.class)
                .getResultList();
    }
}
