package com.store.ecommerce.service.impl;

import com.store.ecommerce.dto.ProductDTO;
import com.store.ecommerce.entity.Category;
import com.store.ecommerce.entity.Product;
import com.store.ecommerce.repository.CategoryRepository;
import com.store.ecommerce.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("ProductServiceImpl")
public class ProductServiceImplTest extends BaseServiceTest {

    @Mock
    private ProductRepository productRepository;
    @Mock
    private CategoryRepository categoryRepository;

    private ProductServiceImpl service;
    private Category shades;
    private Category sport;

    @BeforeEach
    void setUp() {
        service = new ProductServiceImpl(productRepository, categoryRepository, transactionManager);
        shades = buildCategory(1, "Shades");
        sport = buildCategory(2, "Sport");
    }

    // ════════════════════════════════════════════════════════════════════════
    // getAllProducts()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("getAllProducts()")
    class GetAllProducts {

        @Test
        @DisplayName("maps every product returned by the repository to a DTO")
        void mapsList() {
            when(productRepository.findAll()).thenReturn(List.of(
                    buildProduct(1, "Aviator", bd("99.99"), 10, shades),
                    buildProduct(2, "Wayfarer", bd("129.99"), 5, sport)
            ));

            List<ProductDTO> result = service.getAllProducts();

            assertEquals(2, result.size());
            assertEquals("Aviator", result.get(0).getName());
            assertEquals("Shades", result.get(0).getCategoryName());
            assertEquals("Wayfarer", result.get(1).getName());
        }

        @Test
        @DisplayName("returns empty list when repository is empty")
        void empty_returnsEmpty() {
            when(productRepository.findAll()).thenReturn(List.of());
            assertTrue(service.getAllProducts().isEmpty());
        }

        @Test
        @DisplayName("product with null category maps categoryName to 'Uncategorized'")
        void nullCategory_mapsToUncategorized() {
            when(productRepository.findAll())
                    .thenReturn(List.of(buildProduct(3, "NoCategory", bd("50.00"), 3, null)));

            assertEquals("Uncategorized", service.getAllProducts().get(0).getCategoryName());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // getProductById()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("getProductById()")
    class GetProductById {

        @Test
        @DisplayName("returns mapped DTO when product exists")
        void existing_returnsDto() {
            when(productRepository.findById(1))
                    .thenReturn(buildProduct(1, "Oakley", bd("150.00"), 8, shades));

            ProductDTO dto = service.getProductById(1);

            assertNotNull(dto);
            assertEquals(1, dto.getId());
            assertEquals("Oakley", dto.getName());
            assertEquals("Shades", dto.getCategoryName());
            assertEquals(0, bd("150.00").compareTo(dto.getPrice()));
            assertEquals(8, dto.getStockQuantity());
        }

        @Test
        @DisplayName("returns null when product is not found")
        void missing_returnsNull() {
            when(productRepository.findById(anyInt())).thenReturn(null);
            assertNull(service.getProductById(999));
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // addProduct()  — null imageStream to skip file I/O
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("addProduct()")
    class AddProduct {

        private ProductDTO dto(String name, String categoryName) {
            ProductDTO d = new ProductDTO();
            d.setName(name);
            d.setDescription("A fine product");
            d.setPrice(bd("89.99"));
            d.setStockQuantity(10);
            d.setCategoryName(categoryName);
            return d;
        }

        @Test
        @DisplayName("persists product with resolved category")
        void savesProductWithCategory() throws Exception {
            when(categoryRepository.findByName("Shades")).thenReturn(shades);

            service.addProduct(dto("Maui Jim", "Shades"), null, null);

            ArgumentCaptor<Product> cap = ArgumentCaptor.forClass(Product.class);
            verify(productRepository).save(cap.capture());
            assertEquals("Maui Jim", cap.getValue().getName());
            assertEquals(shades, cap.getValue().getCategory());
        }

        @Test
        @DisplayName("imageUrl is null when no imageStream is supplied")
        void noStream_nullImageUrl() throws Exception {
            when(categoryRepository.findByName("Shades")).thenReturn(shades);

            service.addProduct(dto("Lens King", "Shades"), null, null);

            ArgumentCaptor<Product> cap = ArgumentCaptor.forClass(Product.class);
            verify(productRepository).save(cap.capture());
            assertNull(cap.getValue().getImageUrl());
        }

        @Test
        @DisplayName("falls back to 'Uncategorized' when the named category doesn't exist")
        void unknownCategory_fallsBack() throws Exception {
            Category unc = buildCategory(99, "Uncategorized");
            when(categoryRepository.findByName("Ghost")).thenReturn(null);
            when(categoryRepository.findByName("Uncategorized")).thenReturn(unc);

            service.addProduct(dto("X", "Ghost"), null, null);

            ArgumentCaptor<Product> cap = ArgumentCaptor.forClass(Product.class);
            verify(productRepository).save(cap.capture());
            assertEquals(unc, cap.getValue().getCategory());
        }

        @Test
        @DisplayName("all scalar DTO fields are transferred to the saved entity")
        void allFieldsMapped() throws Exception {
            when(categoryRepository.findByName("Sport")).thenReturn(sport);
            ProductDTO d = dto("SpeedReader", "Sport");
            d.setDescription("Fast frames");

            service.addProduct(d, null, null);

            ArgumentCaptor<Product> cap = ArgumentCaptor.forClass(Product.class);
            verify(productRepository).save(cap.capture());
            Product saved = cap.getValue();
            assertEquals("SpeedReader", saved.getName());
            assertEquals("Fast frames", saved.getDescription());
            assertEquals(0, bd("89.99").compareTo(saved.getPrice()));
            assertEquals(10, saved.getStockQuantity());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // updateProduct()  — null imageStream to skip file I/O
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("updateProduct()")
    class UpdateProduct {

        @Test
        @DisplayName("calls repository.update() with the modified product")
        void callsUpdate() throws Exception {
            when(categoryRepository.findByName("Shades")).thenReturn(shades);

            ProductDTO d = new ProductDTO();
            d.setId(5);
            d.setName("Updated Name");
            d.setDescription("Updated Desc");
            d.setPrice(bd("199.99"));
            d.setStockQuantity(3);
            d.setCategoryName("Shades");
            d.setImageURL("existing.jpg");

            service.updateProduct(d, null, null);

            ArgumentCaptor<Product> cap = ArgumentCaptor.forClass(Product.class);
            verify(productRepository).update(cap.capture());
            assertEquals("Updated Name", cap.getValue().getName());
            assertEquals("existing.jpg", cap.getValue().getImageUrl());
        }

        @Test
        @DisplayName("falls back to 'Uncategorized' when category is not found on update")
        void unknownCategory_fallsBack() throws Exception {
            Category unc = buildCategory(99, "Uncategorized");
            when(categoryRepository.findByName("Ghost")).thenReturn(null);
            when(categoryRepository.findByName("Uncategorized")).thenReturn(unc);

            ProductDTO d = new ProductDTO();
            d.setName("Y");
            d.setPrice(bd("10.00"));
            d.setStockQuantity(1);
            d.setCategoryName("Ghost");
            d.setImageURL(null);

            service.updateProduct(d, null, null);

            ArgumentCaptor<Product> cap = ArgumentCaptor.forClass(Product.class);
            verify(productRepository).update(cap.capture());
            assertEquals(unc, cap.getValue().getCategory());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // deleteProduct()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("deleteProduct()")
    class DeleteProduct {

        @Test
        @DisplayName("delegates to repository.deleteById() with the given ID")
        void delegatesToRepository() {
            service.deleteProduct(42);
            verify(productRepository).deleteById(42);
        }

        @Test
        @DisplayName("does not throw when product does not exist (repository returns false)")
        void noThrowWhenNotFound() {
            when(productRepository.deleteById(anyInt())).thenReturn(false);
            assertDoesNotThrow(() -> service.deleteProduct(999));
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // getFilteredProducts()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("getFilteredProducts()")
    class GetFilteredProducts {

        private Product p1, p2, p3;

        @BeforeEach
        void seed() {
            p1 = buildProduct(1, "Aviator", bd("80.00"), 10, shades);
            p2 = buildProduct(2, "Wayfarer", bd("130.00"), 5, shades);
            p3 = buildProduct(3, "RacePace", bd("200.00"), 2, sport);
            when(productRepository.findByAvailable(true)).thenReturn(List.of(p1, p2, p3));
        }

        @Test
        @DisplayName("no filters → returns all available products")
        void noFilters_returnsAll() {
            assertEquals(3, service.getFilteredProducts(null, null, null, null).size());
        }

        @Test
        @DisplayName("category filter narrows via retainAll")
        void categoryFilter() {
            when(productRepository.findByCategory(1)).thenReturn(List.of(p1, p2));
            List<ProductDTO> result = service.getFilteredProducts(1, null, null, null);
            assertEquals(2, result.size());
            assertTrue(result.stream().allMatch(d -> "Shades".equals(d.getCategoryName())));
        }

        @Test
        @DisplayName("price filter narrows via retainAll")
        void priceFilter() {
            when(productRepository.findByPriceBetween(0.0, 100.0)).thenReturn(List.of(p1));
            List<ProductDTO> result = service.getFilteredProducts(null, 0.0, 100.0, null);
            assertEquals(1, result.size());
            assertEquals("Aviator", result.get(0).getName());
        }

        @Test
        @DisplayName("only minPrice → maxPrice defaults to Double.MAX_VALUE")
        void onlyMinPrice() {
            when(productRepository.findByPriceBetween(eq(100.0), eq(Double.MAX_VALUE)))
                    .thenReturn(List.of(p2, p3));
            assertEquals(2, service.getFilteredProducts(null, 100.0, null, null).size());
        }

        @Test
        @DisplayName("only maxPrice → minPrice defaults to 0.0")
        void onlyMaxPrice() {
            when(productRepository.findByPriceBetween(eq(0.0), eq(150.0)))
                    .thenReturn(List.of(p1, p2));
            assertEquals(2, service.getFilteredProducts(null, null, 150.0, null).size());
        }

        @Test
        @DisplayName("search filter narrows by name substring")
        void searchFilter() {
            when(productRepository.findByNameContaining("Race")).thenReturn(List.of(p3));
            List<ProductDTO> result = service.getFilteredProducts(null, null, null, "Race");
            assertEquals(1, result.size());
            assertEquals("RacePace", result.get(0).getName());
        }

        @Test
        @DisplayName("blank/whitespace search is ignored (not forwarded to repository)")
        void blankSearch_ignored() {
            assertEquals(3, service.getFilteredProducts(null, null, null, "   ").size());
            verify(productRepository, never()).findByNameContaining(any());
        }

        @Test
        @DisplayName("all three filters combine via successive retainAll intersections")
        void allFilters_intersection() {
            when(productRepository.findByCategory(1)).thenReturn(List.of(p1, p2));
            when(productRepository.findByPriceBetween(0.0, 100.0)).thenReturn(List.of(p1));
            when(productRepository.findByNameContaining("Avi")).thenReturn(List.of(p1));

            List<ProductDTO> result = service.getFilteredProducts(1, 0.0, 100.0, "Avi");

            assertEquals(1, result.size());
            assertEquals("Aviator", result.get(0).getName());
        }

        @Test
        @DisplayName("returns empty list when filter intersection is empty")
        void noIntersection_returnsEmpty() {
            when(productRepository.findByCategory(2)).thenReturn(List.of(p3));
            when(productRepository.findByPriceBetween(0.0, 50.0)).thenReturn(List.of());

            assertTrue(service.getFilteredProducts(2, 0.0, 50.0, null).isEmpty());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // getMaxPrice()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("getMaxPrice()")
    class GetMaxPrice {

        @Test
        @DisplayName("returns the BigDecimal from the repository directly")
        void returnsRepositoryValue() {
            when(productRepository.findMaxPrice()).thenReturn(bd("499.99"));
            assertEquals(0, bd("499.99").compareTo(service.getMaxPrice()));
        }

        @Test
        @DisplayName("returns the fallback 500 value when repository signals no products")
        void fallback500_passedThrough() {
            when(productRepository.findMaxPrice()).thenReturn(BigDecimal.valueOf(500));
            assertEquals(0, BigDecimal.valueOf(500).compareTo(service.getMaxPrice()));
        }
    }
}