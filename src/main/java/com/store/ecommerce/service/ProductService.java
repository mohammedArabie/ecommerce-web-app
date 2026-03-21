package com.store.ecommerce.service;

import com.store.ecommerce.dto.ProductDto;

import java.util.List;

public interface ProductService {
    List<ProductDto> getAllProducts();
    void addProduct(ProductDto dto);
    void updateProduct(ProductDto dto);
    ProductDto getProductById(Integer id);
    void deleteProduct(Integer id);
}
