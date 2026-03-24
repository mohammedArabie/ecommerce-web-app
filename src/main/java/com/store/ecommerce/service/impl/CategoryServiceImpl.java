package com.store.ecommerce.service.impl;

import com.store.ecommerce.dto.CategoryDto;
import com.store.ecommerce.entity.Category;
import com.store.ecommerce.persistence.transaction.TransactionManager;
import com.store.ecommerce.repository.CategoryRepository;
import com.store.ecommerce.repository.ProductRepository;
import com.store.ecommerce.service.CategoryService;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final TransactionManager transactionManager;

    public CategoryServiceImpl(CategoryRepository categoryRepository,
                               TransactionManager transactionManager) {
        this.categoryRepository = categoryRepository;
        this.transactionManager = transactionManager;
    }

    @Override
    public List<CategoryDto> getAllCategories() {
        return transactionManager.executeReadOnly(() -> {
            List<Category> categories = categoryRepository.findAll();
            return categories.stream()
                    .map(this::mapToCategoryDto)
                    .toList();
        });
    }

    @Override
    public void addCategory(CategoryDto dto) {
        transactionManager.execute(() -> {
            Category category = new Category();
            category.setName(dto.getName());
            category.setDescription(dto.getDescription());

            categoryRepository.save(category);

        });
    }

    @Override
    public void updateCategory(CategoryDto dto) {
        transactionManager.execute(() -> {
            Category category = categoryRepository.findById(dto.getId());
            category.setName(dto.getName());
            category.setDescription(dto.getDescription());

            categoryRepository.update(category);
        });
    }

    @Override
    public CategoryDto getCategoryById(Integer id) {
        return transactionManager.executeReadOnly(() -> {
            Category category = categoryRepository.findById(id);
            if (category == null) {
                return null;
            }
            return mapToCategoryDto(category);
        });
    }

    @Override
    public void deleteCategory(Integer id) {
        transactionManager.execute(() ->{
            categoryRepository.deleteById(id);
        });
    }

    private CategoryDto mapToCategoryDto(Category category){
        return new CategoryDto(
                category.getId(),
                category.getName(),
                category.getDescription()

        );
    }
}