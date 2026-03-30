package com.store.ecommerce.repository.impl;

import com.store.ecommerce.entity.Category;
import com.store.ecommerce.entity.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ProductRepositoryImpl")
public class ProductRepositoryImplTest extends BaseRepositoryTest {

    private Category catShades;
    private Category catSport;

    private ProductRepositoryImpl repo() {
        return new ProductRepositoryImpl(context);
    }

    @BeforeEach
    void setUpCategories() {
        catShades = buildCategory("Shades");
        catSport = buildCategory("Sport");
        em.persist(catShades);
        em.persist(catSport);
    }

    @Nested
    @DisplayName("save()")
    class Save {

        @Test
        @DisplayName("assigns a generated ID after persist")
        void assignsId() {
            Product p = buildProduct("Ray-Ban Classic", bd("99.99"), 10, catShades);
            repo().save(p);
            em.flush();

            assertNotNull(p.getId());
            assertTrue(p.getId() > 0);
        }

        @Test
        @DisplayName("persists all scalar fields faithfully")
        void persistsFields() {
            Product p = buildProduct("Oakley Radar", bd("149.99"), 5, catSport);
            repo().save(p);
            em.flush();
            em.clear();

            Product found = em.find(Product.class, p.getId());
            assertEquals("Oakley Radar", found.getName());
            assertEquals(0, bd("149.99").compareTo(found.getPrice()));
            assertEquals(5, found.getStockQuantity());
        }

        @Test
        @DisplayName("product without a category is persisted with null category")
        void noCategory_categoryIsNull() {
            Product p = buildProduct("Generic Frame", bd("29.99"), 20, null);
            repo().save(p);
            em.flush();
            em.clear();

            Product found = em.find(Product.class, p.getId());
            assertNull(found.getCategory());
        }
    }

    @Nested
    @DisplayName("findById()")
    class FindById {

        @Test
        @DisplayName("returns product for existing ID")
        void existing_returnsProduct() {
            Product p = buildProduct("Maui Jim", bd("199.00"), 3, catShades);
            persistAll(catShades, p);      // catShades already persisted in @BeforeEach, but flush needed

            Product found = repo().findById(p.getId());
            assertNotNull(found);
            assertEquals("Maui Jim", found.getName());
        }

        @Test
        @DisplayName("returns null for non-existent ID")
        void nonExistent_returnsNull() {
            assertNull(repo().findById(Integer.MAX_VALUE));
        }
    }

    @Nested
    @DisplayName("deleteById()")
    class DeleteById {

        @Test
        @DisplayName("returns true and product is removed when ID exists")
        void existing_deletesAndReturnsTrue() {
            Product p = buildProduct("DeleteMe", bd("10.00"), 1, catShades);
            em.flush(); // flush the category first
            persistAll(p);
            Integer id = p.getId();

            assertTrue(repo().deleteById(id));
            em.flush();
            assertNull(em.find(Product.class, id));
        }

        @Test
        @DisplayName("returns false when ID does not exist")
        void nonExistent_returnsFalse() {
            assertFalse(repo().deleteById(Integer.MAX_VALUE));
        }
    }

    @Nested
    @DisplayName("update()")
    class Update {

        @Test
        @DisplayName("merges price and stock changes")
        void updatesPriceAndStock() {
            em.flush();
            Product p = buildProduct("Updatable", bd("50.00"), 10, catShades);
            persistAll(p);
            em.clear();

            p.setPrice(bd("75.00"));
            p.setStockQuantity(20);
            repo().update(p);
            em.flush();
            em.clear();

            Product reloaded = em.find(Product.class, p.getId());
            assertEquals(0, bd("75.00").compareTo(reloaded.getPrice()));
            assertEquals(20, reloaded.getStockQuantity());
        }
    }

    @Nested
    @DisplayName("findAll()")
    class FindAll {

        @Test
        @DisplayName("returns empty list when no products exist")
        void empty_returnsEmptyList() {
            em.flush();
            assertTrue(repo().findAll().isEmpty());
        }

        @Test
        @DisplayName("returns all persisted products regardless of category")
        void multipleProducts_returnsAll() {
            em.flush();
            persistAll(
                    buildProduct("P1", bd("10.00"), 1, catShades),
                    buildProduct("P2", bd("20.00"), 2, catSport),
                    buildProduct("P3", bd("30.00"), 3, null)
            );
            assertEquals(3, repo().findAll().size());
        }
    }

    @Nested
    @DisplayName("findByCategory()")
    class FindByCategory {

        @BeforeEach
        void flush() {
            em.flush();
        }

        @Test
        @DisplayName("returns only products that belong to the given category")
        void matchingCategory_returnsProducts() {
            persistAll(
                    buildProduct("Shade-A", bd("50.00"), 5, catShades),
                    buildProduct("Shade-B", bd("60.00"), 3, catShades),
                    buildProduct("Sport-A", bd("80.00"), 2, catSport)
            );

            List<Product> result = repo().findByCategory(catShades.getId());

            assertEquals(2, result.size());
            assertTrue(result.stream().allMatch(p -> "Shades".equals(p.getCategory().getName())));
        }

        @Test
        @DisplayName("returns empty list when category has no products")
        void emptyCategory_returnsEmpty() {
            // catSport has no products
            assertTrue(repo().findByCategory(catSport.getId()).isEmpty());
        }

        @Test
        @DisplayName("returns empty list for a category ID that does not exist")
        void nonExistentCategoryId_returnsEmpty() {
            assertTrue(repo().findByCategory(Integer.MAX_VALUE).isEmpty());
        }

        @Test
        @DisplayName("does not return products from a different category")
        void differentCategory_notReturned() {
            persistAll(buildProduct("Sport-Only", bd("100.00"), 1, catSport));

            List<Product> result = repo().findByCategory(catShades.getId());
            assertTrue(result.isEmpty());
        }
    }

    @Nested
    @DisplayName("findByNameContaining()")
    class FindByNameContaining {

        @BeforeEach
        void seedAndFlush() {
            em.persist(buildProduct("Ray-Ban Aviator", bd("120.00"), 4, catShades));
            em.persist(buildProduct("Ray-Ban Wayfarer", bd("130.00"), 2, catShades));
            em.persist(buildProduct("Oakley RadarPace", bd("200.00"), 1, catSport));
            em.persist(buildProduct("Prada Sport", bd("350.00"), 3, catSport));
            em.flush();
        }

        @Test
        @DisplayName("returns products whose name contains the substring")
        void partialMatch_returnsMatches() {
            List<Product> result = repo().findByNameContaining("Ray-Ban");
            assertEquals(2, result.size());
        }

        @Test
        @DisplayName("single-character substring matches any containing name")
        void singleChar_broadMatch() {
            List<Product> result = repo().findByNameContaining("a");
            // "Ray-Ban Aviator", "Ray-Ban Wayfarer", "RadarPace", "Prada Sport" all contain 'a'
            assertFalse(result.isEmpty());
        }

        @Test
        @DisplayName("exact full name returns exactly that product")
        void exactName_returnsSingle() {
            List<Product> result = repo().findByNameContaining("Prada Sport");
            assertEquals(1, result.size());
            assertEquals("Prada Sport", result.get(0).getName());
        }

        @Test
        @DisplayName("returns empty list when no name contains the substring")
        void noMatch_returnsEmpty() {
            List<Product> result = repo().findByNameContaining("Versace");
            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("empty substring matches all products")
        void emptySubstring_matchesAll() {
            List<Product> result = repo().findByNameContaining("");
            assertEquals(4, result.size());
        }
    }

    @Nested
    @DisplayName("findByPriceBetween()")
    class FindByPriceBetween {

        @BeforeEach
        void seedAndFlush() {
            em.persist(buildProduct("Cheap", bd("20.00"), 10, catShades));
            em.persist(buildProduct("Mid", bd("100.00"), 5, catShades));
            em.persist(buildProduct("Premium", bd("300.00"), 2, catSport));
            em.flush();
        }

        @Test
        @DisplayName("returns products whose price is strictly within range")
        void inRange_returnsMatches() {
            List<Product> result = repo().findByPriceBetween(50.0, 200.0);
            assertEquals(1, result.size());
            assertEquals("Mid", result.get(0).getName());
        }

        @Test
        @DisplayName("BETWEEN is inclusive: exact boundary values are included")
        void exactBoundary_included() {
            List<Product> result = repo().findByPriceBetween(20.0, 100.0);
            assertEquals(2, result.size()); // 20.00 and 100.00 both qualify
        }

        @Test
        @DisplayName("returns all products when range covers the full spectrum")
        void wideRange_returnsAll() {
            List<Product> result = repo().findByPriceBetween(0.0, 1000.0);
            assertEquals(3, result.size());
        }

        @Test
        @DisplayName("returns empty list when no product falls in the range")
        void noProductInRange_returnsEmpty() {
            List<Product> result = repo().findByPriceBetween(500.0, 1000.0);
            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("returns empty list when min > max (inverted range)")
        void invertedRange_returnsEmpty() {
            List<Product> result = repo().findByPriceBetween(200.0, 50.0);
            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("single-point range (min == max) returns only that price")
        void singlePoint_returnsExactPrice() {
            List<Product> result = repo().findByPriceBetween(100.0, 100.0);
            assertEquals(1, result.size());
            assertEquals("Mid", result.get(0).getName());
        }
    }

    @Nested
    @DisplayName("findByAvailable()")
    class FindByAvailable {

        @BeforeEach
        void seedAndFlush() {
            em.persist(buildProduct("In-Stock-A", bd("50.00"), 5, catShades));
            em.persist(buildProduct("In-Stock-B", bd("75.00"), 1, catSport));
            em.persist(buildProduct("OutOfStock", bd("90.00"), 0, catShades));
            em.flush();
        }

        @Test
        @DisplayName("true returns only products with stock > 0")
        void available_true_returnsInStockProducts() {
            List<Product> result = repo().findByAvailable(true);
            assertEquals(2, result.size());
            assertTrue(result.stream().allMatch(p -> p.getStockQuantity() > 0));
        }

        @Test
        @DisplayName("false returns only products with stock == 0")
        void available_false_returnsOutOfStockProducts() {
            List<Product> result = repo().findByAvailable(false);
            assertEquals(1, result.size());
            assertEquals(0, result.get(0).getStockQuantity());
        }

        @Test
        @DisplayName("available=true returns empty list when all products are out of stock")
        void allOutOfStock_availableTrue_returnsEmpty() {
            // Manually clear to a all-zero-stock scenario
            em.createQuery("UPDATE Product p SET p.stockQuantity = 0").executeUpdate();
            em.flush();

            assertTrue(repo().findByAvailable(true).isEmpty());
        }

        @Test
        @DisplayName("available=false returns empty list when all products have stock")
        void allInStock_availableFalse_returnsEmpty() {
            // Set the out-of-stock product to have stock
            em.createQuery("UPDATE Product p SET p.stockQuantity = 1 WHERE p.stockQuantity = 0")
                    .executeUpdate();
            em.flush();

            assertTrue(repo().findByAvailable(false).isEmpty());
        }
    }

    // ────────────────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("findAllOrderByPrice()")
    class FindAllOrderByPrice {

        @BeforeEach
        void seedAndFlush() {
            em.persist(buildProduct("Mid", bd("100.00"), 3, catShades));
            em.persist(buildProduct("Cheap", bd("30.00"), 7, catSport));
            em.persist(buildProduct("Premium", bd("250.00"), 1, catShades));
            em.flush();
        }

        @Test
        @DisplayName("ascending=true returns products ordered cheapest first")
        void ascending_orderedCheapestFirst() {
            List<Product> result = repo().findAllOrderByPrice(true);
            assertEquals(3, result.size());
            assertTrue(result.get(0).getPrice().compareTo(result.get(1).getPrice()) <= 0);
            assertTrue(result.get(1).getPrice().compareTo(result.get(2).getPrice()) <= 0);
        }

        @Test
        @DisplayName("ascending=false returns products ordered most expensive first")
        void descending_orderedMostExpensiveFirst() {
            List<Product> result = repo().findAllOrderByPrice(false);
            assertEquals(3, result.size());
            assertTrue(result.get(0).getPrice().compareTo(result.get(1).getPrice()) >= 0);
            assertTrue(result.get(1).getPrice().compareTo(result.get(2).getPrice()) >= 0);
        }

        @Test
        @DisplayName("returns empty list when there are no products")
        void empty_returnsEmpty() {
            em.createQuery("DELETE FROM Product").executeUpdate();
            em.flush();
            assertTrue(repo().findAllOrderByPrice(true).isEmpty());
        }

        @Test
        @DisplayName("single product is returned regardless of sort direction")
        void singleProduct_returnedBothDirections() {
            em.createQuery("DELETE FROM Product").executeUpdate();
            em.persist(buildProduct("Solo", bd("55.00"), 2, catSport));
            em.flush();

            assertEquals(1, repo().findAllOrderByPrice(true).size());
            assertEquals(1, repo().findAllOrderByPrice(false).size());
        }
    }

    @Nested
    @DisplayName("findMaxPrice()")
    class FindMaxPrice {

        @Test
        @DisplayName("returns the maximum price when products exist")
        void withProducts_returnsMax() {
            em.flush();
            persistAll(
                    buildProduct("A", bd("50.00"), 3, catShades),
                    buildProduct("B", bd("200.00"), 1, catSport),
                    buildProduct("C", bd("75.00"), 5, catShades)
            );

            BigDecimal max = repo().findMaxPrice();
            assertEquals(0, bd("200.00").compareTo(max));
        }

        @Test
        @DisplayName("returns the fallback value of 500 when no products exist")
        void emptyTable_returnsFallback500() {
            // Table is empty at this point (nothing persisted in this test)
            em.flush();
            BigDecimal max = repo().findMaxPrice();
            assertEquals(0, BigDecimal.valueOf(500).compareTo(max));
        }

        @Test
        @DisplayName("returns price correctly when all products share the same price")
        void allSamePrice_returnsThatPrice() {
            em.flush();
            persistAll(
                    buildProduct("X", bd("99.99"), 2, catShades),
                    buildProduct("Y", bd("99.99"), 4, catSport)
            );

            assertEquals(0, bd("99.99").compareTo(repo().findMaxPrice()));
        }

        @Test
        @DisplayName("returns the single product's price when only one product exists")
        void singleProduct_returnsThatPrice() {
            em.flush();
            persistAll(buildProduct("Solo", bd("123.45"), 1, catShades));
            assertEquals(0, bd("123.45").compareTo(repo().findMaxPrice()));
        }
    }

    // ── Utility ─────────────────────────────────────────────────────────────

    private static BigDecimal bd(String val) {
        return new BigDecimal(val);
    }
}