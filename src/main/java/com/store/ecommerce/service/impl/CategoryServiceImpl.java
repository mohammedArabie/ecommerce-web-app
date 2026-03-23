package com.store.ecommerce.service.impl;

import com.store.ecommerce.dto.CategoryDto;
import com.store.ecommerce.entity.Category;
import com.store.ecommerce.persistence.transaction.TransactionManager;
import com.store.ecommerce.repository.CategoryRepository;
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
        return transactionManager.executeReadOnly(() ->
                categoryRepository.findAll().stream()
                        .map(cat -> new CategoryDto(
                                cat.getId(),
                                cat.getName(),
                                cat.getDescription(),
                                Collections.emptyList()
                        ))
                        .collect(Collectors.toList())
        );
    }
}