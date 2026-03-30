package com.store.ecommerce.repository.impl;

import com.store.ecommerce.entity.Category;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CategoryRepositoryImpl")
public class CategoryRepositoryImplTest extends BaseRepositoryTest {

    private CategoryRepositoryImpl repo() {
        return new CategoryRepositoryImpl(context);
    }


    @Nested
    @DisplayName("save()")
    class Save {

        @Test
        @DisplayName("assigns a generated ID after persist")
        void assignsId() {
            Category cat = buildCategory("Aviators");
            repo().save(cat);
            em.flush();

            assertNotNull(cat.getId());
            assertTrue(cat.getId() > 0);
        }

        @Test
        @DisplayName("persists name and description faithfully")
        void persistsFields() {
            Category cat = buildCategory("Wayfarers");
            repo().save(cat);
            em.flush();
            em.clear();

            Category reloaded = em.find(Category.class, cat.getId());
            assertEquals("Wayfarers", reloaded.getName());
            assertEquals("Description for Wayfarers", reloaded.getDescription());
        }
    }


    @Nested
    @DisplayName("findById()")
    class FindById {

        @Test
        @DisplayName("returns category for existing ID")
        void existing_returnsCategory() {
            Category cat = buildCategory("Sporty");
            persistAll(cat);

            Category found = repo().findById(cat.getId());
            assertNotNull(found);
            assertEquals("Sporty", found.getName());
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
        @DisplayName("returns true and category is gone when ID exists")
        void existing_deletesAndReturnsTrue() {
            Category cat = buildCategory("ToDelete");
            persistAll(cat);
            Integer id = cat.getId();

            boolean result = repo().deleteById(id);

            assertTrue(result);
            em.flush();
            assertNull(em.find(Category.class, id));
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
        @DisplayName("merges name change correctly")
        void updatesName() {
            Category cat = buildCategory("OldName");
            persistAll(cat);
            em.clear();

            cat.setName("NewName");
            repo().update(cat);
            em.flush();
            em.clear();

            assertEquals("NewName", em.find(Category.class, cat.getId()).getName());
        }

        @Test
        @DisplayName("merges description change correctly")
        void updatesDescription() {
            Category cat = buildCategory("Retro");
            persistAll(cat);
            em.clear();

            cat.setDescription("Updated retro description");
            repo().update(cat);
            em.flush();
            em.clear();

            assertEquals("Updated retro description",
                    em.find(Category.class, cat.getId()).getDescription());
        }
    }


    @Nested
    @DisplayName("findAll()")
    class FindAll {

        @Test
        @DisplayName("returns empty list when no categories exist")
        void empty_returnsEmptyList() {
            assertTrue(repo().findAll().isEmpty());
        }

        @Test
        @DisplayName("returns all persisted categories")
        void multipleCategories_returnsAll() {
            persistAll(
                    buildCategory("Alpha"),
                    buildCategory("Beta"),
                    buildCategory("Gamma")
            );
            List<Category> all = repo().findAll();
            assertEquals(3, all.size());
        }
    }

    @Nested
    @DisplayName("findByName()")
    class FindByName {

        @Test
        @DisplayName("returns category on exact name match")
        void exactMatch_returnsCategory() {
            persistAll(buildCategory("Polarized"));

            Category found = repo().findByName("Polarized");

            assertNotNull(found);
            assertEquals("Polarized", found.getName());
        }

        @Test
        @DisplayName("returns null when name does not exist")
        void noMatch_returnsNull() {
            persistAll(buildCategory("Existing"));

            assertNull(repo().findByName("NonExistent"));
        }

        @Test
        @DisplayName("returns null on empty table")
        void emptyTable_returnsNull() {
            assertNull(repo().findByName("Anything"));
        }

        @Test
        @DisplayName("returns correct category when multiple categories exist")
        void multipleCategories_returnsCorrectOne() {
            persistAll(
                    buildCategory("Classic"),
                    buildCategory("Modern"),
                    buildCategory("Vintage")
            );

            Category found = repo().findByName("Modern");
            assertNotNull(found);
            assertEquals("Modern", found.getName());
        }

        @Test
        @DisplayName("does not match partial name")
        void partialName_returnsNull() {
            persistAll(buildCategory("Oversized"));

            // "Oversize" is a prefix of "Oversized" — should not match
            assertNull(repo().findByName("Oversize"));
        }

        @Test
        @DisplayName("does not match name with extra trailing whitespace")
        void trailingWhitespace_returnsNull() {
            persistAll(buildCategory("Round"));

            // Stored name has no whitespace, query has trailing space
            assertNull(repo().findByName("Round "));
        }
    }
}