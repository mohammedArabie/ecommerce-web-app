package com.store.ecommerce.repository.impl;

import com.store.ecommerce.entity.Category;
import com.store.ecommerce.persistence.EntityManagerContext;
import com.store.ecommerce.repository.CategoryRepository;

import java.util.List;

public class CategoryRepositoryImpl extends FullRepositoryImpl<Category, Integer> implements CategoryRepository {
    public CategoryRepositoryImpl(EntityManagerContext entityManagerContext) {
        super(entityManagerContext, Category.class);
    }

    @Override
    public Category findByName(String name) {
        List<Category> result = em().createQuery(
                        "select c from Category c where c.name = :categoryName", Category.class)
                .setParameter("categoryName", name)
                .getResultList();
        return result.isEmpty() ? null : result.get(0);

    }
}
