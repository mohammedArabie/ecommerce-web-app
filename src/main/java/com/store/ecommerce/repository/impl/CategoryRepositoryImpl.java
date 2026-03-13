package com.store.ecommerce.repository.impl;

import com.store.ecommerce.entity.Category;
import com.store.ecommerce.repository.CategoryRepository;
import jakarta.persistence.EntityManager;

public class CategoryRepositoryImpl extends JpaRepository<Category, Integer> implements CategoryRepository {
    public CategoryRepositoryImpl(EntityManager entityManager) {
        super(entityManager, Category.class);
    }

    @Override
    public Category findByName(String name) {
        return entityManager.createQuery(
                        "select c from Category c where c.name =: categoryName", Category.class)
                .setParameter("categoryName", name)
                .getSingleResult();
    }
}
