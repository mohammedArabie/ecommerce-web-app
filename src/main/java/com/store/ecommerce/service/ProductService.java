package com.store.ecommerce.service;

import com.store.ecommerce.dto.ProductDTO;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.List;

public interface ProductService {
    List<ProductDTO> getAllProducts();

    void addProduct(ProductDTO dto, InputStream imageStream, String fileExtension, String uploadedPath) throws IOException;

    void updateProduct(ProductDTO dto, InputStream imageStream, String fileExtension, String uploadedPath) throws IOException;

    ProductDTO getProductById(Integer id);

    void deleteProduct(Integer id);

    List<ProductDTO> getFilteredProducts(Integer categoryId, Double minPrice, Double maxPrice, String search);

    BigDecimal getMaxPrice();
}
