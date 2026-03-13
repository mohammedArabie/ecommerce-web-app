package com.store.ecommerce.repository;

import com.store.ecommerce.entity.Category;

public interface CategoryRepository extends FullRepository<Category, Integer> {
    Category findByName(String name);
}
