package com.store.ecommerce.service;

import com.store.ecommerce.dto.CategoryDto;
import java.util.List;

public interface CategoryService {
    List<CategoryDto> getAllCategories();
}
