package com.store.ecommerce.service.Impl;

import com.store.ecommerce.Dto.ProductDTO;
import com.store.ecommerce.entity.Product;
import com.store.ecommerce.persistence.EntityManagerContext;
import com.store.ecommerce.persistence.ThreadLocalEntityManagerContext;
import com.store.ecommerce.repository.ProductRepository;
import com.store.ecommerce.repository.impl.ProductRepositoryImpl;
import com.store.ecommerce.service.ProductService;

import java.util.List;

public class ProductServiceImpl implements ProductService {
    private ProductRepository productRepository ;

    public ProductServiceImpl() {
       EntityManagerContext context = new ThreadLocalEntityManagerContext();
        this.productRepository = new ProductRepositoryImpl(context);
    }
    @Override
    public List<ProductDTO> getAllProducts() {
        List<Product>products = productRepository.findAll();
        List<ProductDTO>productDTOList = products.stream().
        map(this::mapToCardDto).
                toList();
        return productDTOList;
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
