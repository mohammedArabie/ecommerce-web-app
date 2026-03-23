package com.store.ecommerce.service;

import com.store.ecommerce.dto.ProductDTO;

import java.math.BigDecimal;
import java.util.List;

public interface ProductService {
    List<ProductDTO> getAllProducts();
    List<ProductDTO> getFilteredProducts(Integer categoryId,
                                         Double minPrice,
                                         Double maxPrice,
                                         String search);
    BigDecimal getMaxPrice();
}
