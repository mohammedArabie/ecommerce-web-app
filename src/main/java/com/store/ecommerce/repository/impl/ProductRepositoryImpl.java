package com.store.ecommerce.repository.impl;

import com.store.ecommerce.entity.Product;
import com.store.ecommerce.repository.ProductRepository;
import jakarta.persistence.EntityManager;

import java.util.List;

public class ProductRepositoryImpl extends JpaRepository<Product, Integer> implements ProductRepository {
    public ProductRepositoryImpl(EntityManager entityManager) {
        super(entityManager, Product.class);
    }

    @Override
    public List<Product> findByCategory(Integer categoryId) {
        return entityManager.createQuery(
                        "SELECT p FROM Product p WHERE p.category.id = :categoryId", Product.class)
                .setParameter("categoryId", categoryId)
                .getResultList();
    }

    @Override
    public List<Product> findByNameContaining(String name) {
        return List.of();
    }

    @Override
    public List<Product> findByPriceBetween(Double minPrice, Double maxPrice) {
        return List.of();
    }

    @Override
    public List<Product> findByAvailable(Boolean available) {
        return List.of();
    }

    @Override
    public List<Product> findAllOrderByPrice(boolean ascending) {
        return List.of();
    }
}
