package com.store.ecommerce.repository;

import com.store.ecommerce.entity.Category;

public interface CategoryRepository extends Repository<Category, Integer> {
    Category findByName(String name);
}
