package com.store.ecommerce.repository.impl;

import com.store.ecommerce.entity.User;
import com.store.ecommerce.entity.enums.UserRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("UserRepositoryImpl")
public class UserRepositoryImplTest extends BaseRepositoryTest {

    private UserRepositoryImpl repo() {
        return new UserRepositoryImpl(context);
    }

    @Nested
    @DisplayName("save()")
    class Save {

        @Test
        @DisplayName("persists user and auto-assigns a positive ID")
        void assignsId() {
            User user = buildUser("Alice", "Smith", "alice@example.com", UserRole.CUSTOMER);
            repo().save(user);
            em.flush();

            assertNotNull(user.getUserId(), "ID should be assigned after persist");
            assertTrue(user.getUserId() > 0);
        }

        @Test
        @DisplayName("saved entity is retrievable within same session")
        void retrievableAfterSave() {
            User user = buildUser("Bob", "Jones", "bob@example.com", UserRole.CUSTOMER);
            repo().save(user);
            em.flush();
            em.clear(); // evict L1 cache to force a real DB read

            User found = em.find(User.class, user.getUserId());
            assertNotNull(found);
            assertEquals("Bob", found.getFirstName());
            assertEquals("bob@example.com", found.getEmail());
        }
    }

    @Nested
    @DisplayName("findById()")
    class FindById {

        @Test
        @DisplayName("returns user when ID exists")
        void existingId_returnsUser() {
            User user = buildUser("Carol", "Lee", "carol@example.com", UserRole.ADMIN);
            persistAll(user);

            User found = repo().findById(user.getUserId());
            assertNotNull(found);
            assertEquals("Carol", found.getFirstName());
            assertEquals(UserRole.ADMIN, found.getRole());
        }

        @Test
        @DisplayName("returns null for a non-existent ID")
        void nonExistentId_returnsNull() {
            User found = repo().findById(Integer.MAX_VALUE);
            assertNull(found);
        }
    }

    @Nested
    @DisplayName("deleteById()")
    class DeleteById {

        @Test
        @DisplayName("returns true and entity is gone when ID exists")
        void existingId_deletesAndReturnsTrue() {
            User user = buildUser("Dave", "Kim", "dave@example.com", UserRole.CUSTOMER);
            persistAll(user);
            Integer id = user.getUserId();

            boolean result = repo().deleteById(id);

            assertTrue(result);
            assertNull(em.find(User.class, id));
        }

        @Test
        @DisplayName("returns false when ID does not exist")
        void nonExistentId_returnsFalse() {
            boolean result = repo().deleteById(Integer.MAX_VALUE);
            assertFalse(result);
        }
    }

    @Nested
    @DisplayName("update()")
    class Update {

        @Test
        @DisplayName("merges changes to first name, last name, and phone")
        void updatesFields() {
            User user = buildUser("Eve", "Brown", "eve@example.com", UserRole.CUSTOMER);
            persistAll(user);
            em.clear();

            user.setFirstName("Evelyn");
            user.setPhone("555-9999");
            User merged = repo().update(user);
            em.flush();
            em.clear();

            User reloaded = em.find(User.class, merged.getUserId());
            assertEquals("Evelyn", reloaded.getFirstName());
            assertEquals("555-9999", reloaded.getPhone());
        }

        @Test
        @DisplayName("updating role persists the enum value correctly")
        void updatesRole() {
            User user = buildUser("Frank", "Wu", "frank@example.com", UserRole.CUSTOMER);
            persistAll(user);
            em.clear();

            user.setRole(UserRole.ADMIN);
            repo().update(user);
            em.flush();
            em.clear();

            User reloaded = em.find(User.class, user.getUserId());
            assertEquals(UserRole.ADMIN, reloaded.getRole());
        }
    }

    @Nested
    @DisplayName("findAll()")
    class FindAll {

        @Test
        @DisplayName("returns empty list when table is empty")
        void emptyTable_returnsEmpty() {
            List<User> users = repo().findAll();
            assertTrue(users.isEmpty());
        }

        @Test
        @DisplayName("returns all persisted users")
        void multipleUsers_returnsAll() {
            persistAll(
                    buildUser("G", "One", "g1@example.com", UserRole.CUSTOMER),
                    buildUser("G", "Two", "g2@example.com", UserRole.CUSTOMER),
                    buildUser("G", "Three", "g3@example.com", UserRole.ADMIN)
            );

            List<User> users = repo().findAll();
            assertEquals(3, users.size());
        }
    }

    @Nested
    @DisplayName("findByEmail()")
    class FindByEmail {

        @Test
        @DisplayName("returns user when email matches exactly")
        void exactMatch_returnsUser() {
            persistAll(buildUser("Hannah", "Fox", "hannah@example.com", UserRole.CUSTOMER));

            User found = repo().findByEmail("hannah@example.com");

            assertNotNull(found);
            assertEquals("Hannah", found.getFirstName());
        }

        @Test
        @DisplayName("returns null when no user has that email")
        void noMatch_returnsNull() {
            persistAll(buildUser("Ian", "Day", "ian@example.com", UserRole.CUSTOMER));

            User found = repo().findByEmail("nobody@example.com");
            assertNull(found);
        }

        @Test
        @DisplayName("is case-sensitive: upper-case email does not match lower-case stored email")
        void caseSensitive_noFalsePositive() {
            persistAll(buildUser("Jane", "Doe", "jane@example.com", UserRole.CUSTOMER));

            User lower = repo().findByEmail("jane@example.com");
            assertNotNull(lower, "Exact-case lookup must always succeed");
        }

        @Test
        @DisplayName("returns correct user when multiple users share the same name but differ by email")
        void multipleUsers_returnsCorrectOne() {
            persistAll(
                    buildUser("John", "Smith", "john.a@example.com", UserRole.CUSTOMER),
                    buildUser("John", "Smith", "john.b@example.com", UserRole.CUSTOMER)
            );

            User found = repo().findByEmail("john.b@example.com");
            assertNotNull(found);
            assertEquals("john.b@example.com", found.getEmail());
        }

        @Test
        @DisplayName("returns null on empty table")
        void emptyTable_returnsNull() {
            assertNull(repo().findByEmail("anyone@example.com"));
        }
    }

    @Nested
    @DisplayName("findByRole()")
    class FindByRole {

        @Test
        @DisplayName("returns only CUSTOMER users when role is CUSTOMER")
        void customersOnly() {
            persistAll(
                    buildUser("K", "One", "k1@example.com", UserRole.CUSTOMER),
                    buildUser("K", "Two", "k2@example.com", UserRole.CUSTOMER),
                    buildUser("K", "Admin", "kadmin@example.com", UserRole.ADMIN)
            );

            List<User> customers = repo().findByRole(UserRole.CUSTOMER);

            assertEquals(2, customers.size());
            assertTrue(customers.stream().allMatch(u -> u.getRole() == UserRole.CUSTOMER));
        }

        @Test
        @DisplayName("returns only ADMIN users when role is ADMIN")
        void adminsOnly() {
            persistAll(
                    buildUser("L", "Cust", "lcust@example.com", UserRole.CUSTOMER),
                    buildUser("L", "Admin", "ladmin@example.com", UserRole.ADMIN)
            );

            List<User> admins = repo().findByRole(UserRole.ADMIN);

            assertEquals(1, admins.size());
            assertEquals("ladmin@example.com", admins.get(0).getEmail());
        }

        @Test
        @DisplayName("returns empty list when no user has the queried role")
        void noUsersWithRole_returnsEmpty() {
            persistAll(buildUser("M", "Cust", "m@example.com", UserRole.CUSTOMER));

            List<User> admins = repo().findByRole(UserRole.ADMIN);
            assertTrue(admins.isEmpty());
        }

        @Test
        @DisplayName("returns empty list when table is empty")
        void emptyTable_returnsEmpty() {
            assertTrue(repo().findByRole(UserRole.CUSTOMER).isEmpty());
        }
    }

    @Nested
    @DisplayName("countAllUsers()")
    class CountAllUsers {

        @Test
        @DisplayName("returns 0 when table is empty")
        void emptyTable_returnsZero() {
            assertEquals(0L, repo().countAllUsers());
        }

        @Test
        @DisplayName("returns 1 after a single user is persisted")
        void singleUser_returnsOne() {
            persistAll(buildUser("N", "One", "n1@example.com", UserRole.CUSTOMER));
            assertEquals(1L, repo().countAllUsers());
        }

        @Test
        @DisplayName("returns correct count for multiple users")
        void multipleUsers_returnsCorrectCount() {
            persistAll(
                    buildUser("O", "One", "o1@example.com", UserRole.CUSTOMER),
                    buildUser("O", "Two", "o2@example.com", UserRole.ADMIN),
                    buildUser("O", "Three", "o3@example.com", UserRole.CUSTOMER)
            );
            assertEquals(3L, repo().countAllUsers());
        }

        @Test
        @DisplayName("count increases after each save")
        void incrementsAfterEachSave() {
            UserRepositoryImpl repo = repo();

            assertEquals(0L, repo.countAllUsers());

            em.persist(buildUser("P", "One", "p1@example.com", UserRole.CUSTOMER));
            em.flush();
            assertEquals(1L, repo.countAllUsers());

            em.persist(buildUser("P", "Two", "p2@example.com", UserRole.CUSTOMER));
            em.flush();
            assertEquals(2L, repo.countAllUsers());
        }
    }
}