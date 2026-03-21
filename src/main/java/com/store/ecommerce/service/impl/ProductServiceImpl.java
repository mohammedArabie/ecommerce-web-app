package com.store.ecommerce.service.impl;

import com.store.ecommerce.dto.CategoryDto;
import com.store.ecommerce.dto.ProductDto;
import com.store.ecommerce.entity.Category;
import com.store.ecommerce.entity.Product;
import com.store.ecommerce.persistence.transaction.TransactionManager;
import com.store.ecommerce.repository.ProductRepository;
import com.store.ecommerce.service.ProductService;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository ;
    private  final TransactionManager transactionManager;

    public ProductServiceImpl(ProductRepository productRepository,TransactionManager transactionManager) {
        this.productRepository = productRepository;
        this.transactionManager = transactionManager;
    }
    @Override
    public List<ProductDto> getAllProducts() {
        return transactionManager.executeReadOnly(() -> {
            List<Product> products = productRepository.findAll();

            return products.stream()
                    .map(this::mapToCardDto)
                    .toList();
        });
    }

    @Override
    public void addProduct(ProductDto dto) {
        transactionManager.execute(() -> {
            Product product = new Product();
            product.setName(dto.getName());
            product.setDescription(dto.getDescription());
            product.setImageUrl(dto.getImageURL());
            product.setPrice(dto.getPrice());

            productRepository.save(product);

        });

    }

    @Override
    public void updateProduct(ProductDto dto) {
        transactionManager.execute(() -> {
            Product product = productRepository.findById(dto.getId());
            product.setName(dto.getName());
            product.setDescription(dto.getDescription());
            product.setPrice(dto.getPrice());
            product.setImageUrl(dto.getImageURL());
            productRepository.update(product);
        });
    }

    @Override
    public void deleteProduct(Integer id) {
        transactionManager.execute(() ->{
            productRepository.deleteById(id);
        });
    }

    @Override
    public ProductDto getProductById(Integer id) {
        return transactionManager.executeReadOnly(() -> {
            Product product = productRepository.findById(id);
            if (product == null) {
                return null;
            }
            return mapToCardDto(product);
        });
    }

    private ProductDto mapToCardDto(Product product) {
        return new ProductDto(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getImageUrl(),
                product.getPrice()
        );
    }

    private CategoryDto mapToCategoryDto(Category category) {
        if (category == null) return null;

        return new CategoryDto(
                category.getId(),
                category.getName()
        );
    }
}
