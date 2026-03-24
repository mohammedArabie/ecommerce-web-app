package com.store.ecommerce.service.impl;

import com.store.ecommerce.dto.ProductDTO;
import com.store.ecommerce.entity.Product;
import com.store.ecommerce.persistence.transaction.TransactionManager;
import com.store.ecommerce.repository.ProductRepository;
import com.store.ecommerce.service.ProductService;

import java.io.*;
import java.util.List;
import java.util.UUID;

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
    public void addProduct(ProductDTO dto, InputStream imageStream, String fileExtension) throws IOException {
        String fileName = null;
        if (imageStream != null) {
            String uploadDir = System.getProperty("catalina.home")
                    + File.separator + "uploads"
                    + File.separator + "products";
            File uploadFolder = new File(uploadDir);
            if (!uploadFolder.exists()) uploadFolder.mkdirs();

            fileName = UUID.randomUUID().toString() + fileExtension;
            try (OutputStream out = new FileOutputStream(uploadDir + File.separator + fileName)) {
                imageStream.transferTo(out);
            }
        }

        String finalFileName = fileName;
        transactionManager.execute(() -> {
            Product product = new Product();
            product.setName(dto.getName());
            product.setDescription(dto.getDescription());
            product.setPrice(dto.getPrice());
            product.setImageUrl(finalFileName);
            productRepository.save(product);
        });
    }

    @Override
    public void updateProduct(ProductDTO dto, InputStream imageStream, String fileExtension) throws IOException {
        String fileName = dto.getImageURL();
        if (imageStream != null) {
            String uploadDir = System.getProperty("catalina.home")
                    + File.separator + "uploads"
                    + File.separator + "products";
            File uploadFolder = new File(uploadDir);
            if (!uploadFolder.exists()) uploadFolder.mkdirs();

            fileName = UUID.randomUUID().toString() + fileExtension;
            try (OutputStream out = new FileOutputStream(uploadDir + File.separator + fileName)) {
                imageStream.transferTo(out);
            }
        }

        String finalFileName = fileName;
        transactionManager.execute(() -> {
            Product product = productRepository.findById(dto.getId());
            product.setName(dto.getName());
            product.setDescription(dto.getDescription());
            product.setPrice(dto.getPrice());
            product.setImageUrl(finalFileName);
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
    public ProductDTO getProductById(Integer id) {
        return transactionManager.executeReadOnly(() -> {
            Product product = productRepository.findById(id);
            if (product == null) {
                return null;
            }
            return mapToCardDto(product);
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
