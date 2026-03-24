package com.store.ecommerce.service;

import com.store.ecommerce.dto.ProductDTO;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public interface ProductService {
    List<ProductDTO> getAllProducts();

    void addProduct(ProductDTO dto, InputStream imageStream, String fileExtension) throws IOException;

    void updateProduct(ProductDTO dto, InputStream imageStream, String fileExtension) throws IOException;

    ProductDTO getProductById(Integer id);

    void deleteProduct(Integer id);
}
