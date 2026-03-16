package com.store.ecommerce.service;

import com.store.ecommerce.dto.ProductDTO;

import java.util.List;

public interface ProductService {
    List<ProductDTO> getAllProducts();
}
