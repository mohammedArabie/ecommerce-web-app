package com.store.ecommerce.service.impl;

import com.store.ecommerce.dto.ProductDTO;
import com.store.ecommerce.entity.Product;
import com.store.ecommerce.persistence.transaction.TransactionManager;
import com.store.ecommerce.repository.ProductRepository;
import com.store.ecommerce.service.ProductService;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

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

    @Override
    public List<ProductDTO> getFilteredProducts(Integer categoryId,
                                                Double minPrice,
                                                Double maxPrice,
                                                String search) {
        return transactionManager.executeReadOnly(() -> {
            List<Product> result;
            result = productRepository.findByAvailable(true);
            if (categoryId != null) {
                List<Product> byCat = productRepository.findByCategory(categoryId);
                result.retainAll(byCat);
            }
            if (minPrice != null || maxPrice != null) {
                double min = minPrice != null ? minPrice : 0.0;
                double max = maxPrice != null ? maxPrice : Double.MAX_VALUE;
                List<Product> byPrice = productRepository.findByPriceBetween(min, max);
                result.retainAll(byPrice);
            }
            if (search != null && !search.isBlank()) {
                List<Product> byName = productRepository.findByNameContaining(search.trim());
                result.retainAll(byName);
            }
            return result.stream()
                    .map(this::mapToCardDto)
                    .collect(Collectors.toList());
        });
    }

    @Override
    public BigDecimal getMaxPrice() {
        return transactionManager.executeReadOnly(() ->
                productRepository.findMaxPrice()
        );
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
