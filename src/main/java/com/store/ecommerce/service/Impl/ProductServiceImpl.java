package com.store.ecommerce.service.impl;

import com.store.ecommerce.Dto.ProductDTO;
import com.store.ecommerce.entity.Product;
import com.store.ecommerce.persistence.EntityManagerContext;
import com.store.ecommerce.persistence.ThreadLocalEntityManagerContext;
import com.store.ecommerce.persistence.transaction.TransactionManager;
import com.store.ecommerce.repository.ProductRepository;
import com.store.ecommerce.repository.impl.ProductRepositoryImpl;
import com.store.ecommerce.service.ProductService;

import java.util.List;

public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository ;
    private  final TransactionManager transactionManager;

    public ProductServiceImpl(ProductRepository productRepository,TransactionManager transactionManager) {
        this.productRepository = productRepository;
        this.transactionManager = transactionManager;
    }
    @Override
    public List<ProductDTO> getAllProducts() {
        return transactionManager.executeReadOnly(() -> {
            List<Product> products = productRepository.findAll();

            return products.stream()
                    .map(this::mapToCardDto)
                    .toList();
        });
    }

    private ProductDTO mapToCardDto(Product product) {
        return new ProductDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getImageUrl(),
                product.getPrice()
        );
    }
}
