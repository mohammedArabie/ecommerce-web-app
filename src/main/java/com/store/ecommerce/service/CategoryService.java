package com.store.ecommerce.service;

import com.store.ecommerce.dto.CategoryDto;

import java.util.List;

public interface CategoryService {
    List<CategoryDto> getAllCategories();

    void addCategory(CategoryDto dto);

    void updateCategory(CategoryDto dto);

    CategoryDto getCategoryById(Integer id);

    void deleteCategory(Integer id);
}
