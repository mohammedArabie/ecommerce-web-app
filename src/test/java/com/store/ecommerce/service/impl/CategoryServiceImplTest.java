package com.store.ecommerce.service.impl;

import com.store.ecommerce.dto.CategoryDto;
import com.store.ecommerce.entity.Category;
import com.store.ecommerce.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("CategoryServiceImpl")
public class CategoryServiceImplTest extends BaseServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    private CategoryServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new CategoryServiceImpl(categoryRepository, transactionManager);
    }

    // ════════════════════════════════════════════════════════════════════════
    // getAllCategories()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("getAllCategories()")
    class GetAllCategories {

        @Test
        @DisplayName("returns a DTO list mapped from all repository categories")
        void mapsAllCategories() {
            when(categoryRepository.findAll()).thenReturn(List.of(
                    buildCategory(1, "Shades"),
                    buildCategory(2, "Sport")
            ));

            List<CategoryDto> result = service.getAllCategories();

            assertEquals(2, result.size());
            assertEquals("Shades", result.get(0).getName());
            assertEquals("Sport", result.get(1).getName());
        }

        @Test
        @DisplayName("returns empty list when no categories exist")
        void empty_returnsEmpty() {
            when(categoryRepository.findAll()).thenReturn(List.of());
            assertTrue(service.getAllCategories().isEmpty());
        }

        @Test
        @DisplayName("DTO contains id, name, and description from the entity")
        void allFieldsMapped() {
            Category cat = buildCategory(5, "Vintage");
            when(categoryRepository.findAll()).thenReturn(List.of(cat));

            CategoryDto dto = service.getAllCategories().get(0);

            assertEquals(5, dto.getId());
            assertEquals("Vintage", dto.getName());
            assertEquals("Desc Vintage", dto.getDescription());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // getCategoryById()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("getCategoryById()")
    class GetCategoryById {

        @Test
        @DisplayName("returns mapped DTO when category exists")
        void existing_returnsDto() {
            when(categoryRepository.findById(3)).thenReturn(buildCategory(3, "Rimless"));

            CategoryDto dto = service.getCategoryById(3);

            assertNotNull(dto);
            assertEquals(3, dto.getId());
            assertEquals("Rimless", dto.getName());
        }

        @Test
        @DisplayName("returns null when category is not found")
        void missing_returnsNull() {
            when(categoryRepository.findById(anyInt())).thenReturn(null);
            assertNull(service.getCategoryById(999));
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // addCategory()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("addCategory()")
    class AddCategory {

        @Test
        @DisplayName("persists a new Category with the DTO's name and description")
        void persistsCategory() {
            CategoryDto dto = new CategoryDto(null, "Tortoiseshell", "Classic pattern");

            service.addCategory(dto);

            ArgumentCaptor<Category> cap = ArgumentCaptor.forClass(Category.class);
            verify(categoryRepository).save(cap.capture());
            Category saved = cap.getValue();
            assertEquals("Tortoiseshell", saved.getName());
            assertEquals("Classic pattern", saved.getDescription());
        }

        @Test
        @DisplayName("a null description is passed through without error")
        void nullDescription_noError() {
            CategoryDto dto = new CategoryDto(null, "No Desc", null);
            assertDoesNotThrow(() -> service.addCategory(dto));

            ArgumentCaptor<Category> cap = ArgumentCaptor.forClass(Category.class);
            verify(categoryRepository).save(cap.capture());
            assertNull(cap.getValue().getDescription());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // updateCategory()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("updateCategory()")
    class UpdateCategory {

        @Test
        @DisplayName("fetches category by ID and applies the new name and description")
        void updatesFields() {
            Category existing = buildCategory(4, "OldName");
            when(categoryRepository.findById(4)).thenReturn(existing);

            CategoryDto dto = new CategoryDto(4, "NewName", "New description");
            service.updateCategory(dto);

            assertEquals("NewName", existing.getName());
            assertEquals("New description", existing.getDescription());
            verify(categoryRepository).update(existing);
        }

        @Test
        @DisplayName("allows description to be cleared (set to null)")
        void clearDescription() {
            Category existing = buildCategory(5, "Existing");
            when(categoryRepository.findById(5)).thenReturn(existing);

            service.updateCategory(new CategoryDto(5, "Existing", null));

            assertNull(existing.getDescription());
            verify(categoryRepository).update(existing);
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // deleteCategory()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("deleteCategory()")
    class DeleteCategory {

        @Test
        @DisplayName("delegates to repository.deleteById() with the given ID")
        void delegatesToRepository() {
            service.deleteCategory(7);
            verify(categoryRepository).deleteById(7);
        }

        @Test
        @DisplayName("does not throw when category does not exist")
        void noThrowWhenNotFound() {
            when(categoryRepository.deleteById(anyInt())).thenReturn(false);
            assertDoesNotThrow(() -> service.deleteCategory(999));
        }
    }
}