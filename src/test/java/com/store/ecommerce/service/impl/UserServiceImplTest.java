package com.store.ecommerce.service.impl;

import com.store.ecommerce.dto.UserDto;
import com.store.ecommerce.entity.User;
import com.store.ecommerce.entity.enums.UserRole;
import com.store.ecommerce.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@DisplayName("UserServiceImpl")
public class UserServiceImplTest extends BaseServiceTest {

    @Mock
    private UserRepository userRepository;

    private UserServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new UserServiceImpl(userRepository, transactionManager);
    }

    // ════════════════════════════════════════════════════════════════════════
    // login()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("login()")
    class Login {

        @Test
        @DisplayName("returns UserDto when email exists and password matches")
        void validCredentials_returnsDto() {
            String rawPass = "secret123";
            User user = buildUserWithPassword(1, "alice@example.com", rawPass);
            when(userRepository.findByEmail("alice@example.com")).thenReturn(user);

            UserDto result = service.login("alice@example.com", rawPass);

            assertNotNull(result);
            assertEquals("alice@example.com", result.getEmail());
            assertEquals(1, result.getId());
        }

        @Test
        @DisplayName("returns null when email is not registered")
        void unknownEmail_returnsNull() {
            when(userRepository.findByEmail("ghost@example.com")).thenReturn(null);

            assertNull(service.login("ghost@example.com", "any"));
        }

        @Test
        @DisplayName("returns null when password does not match the stored hash")
        void wrongPassword_returnsNull() {
            User user = buildUserWithPassword(2, "bob@example.com", "correctPass");
            when(userRepository.findByEmail("bob@example.com")).thenReturn(user);

            assertNull(service.login("bob@example.com", "wrongPass"));
        }

        @Test
        @DisplayName("maps all DTO fields (firstName, lastName, role, etc.)")
        void mapsAllDtoFields() {
            User user = buildUser(3, "Carol", "carol@example.com", UserRole.ADMIN);
            user.setPasswordHash(BCrypt.hashpw("pw", BCrypt.gensalt()));
            when(userRepository.findByEmail("carol@example.com")).thenReturn(user);

            user.setLastName("Lee");

            UserDto dto = service.login("carol@example.com", "pw");

            assertNotNull(dto);
            assertEquals("Carol", dto.getFirstName());
            assertEquals("Lee", dto.getLastName());
            assertEquals(UserRole.ADMIN, dto.getRole());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // isEmailTaken()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("isEmailTaken()")
    class IsEmailTaken {

        @Test
        @DisplayName("returns true when email belongs to an existing user")
        void existingEmail_returnsTrue() {
            when(userRepository.findByEmail("taken@example.com"))
                    .thenReturn(buildUser(1, "X", "taken@example.com", UserRole.CUSTOMER));

            assertTrue(service.isEmailTaken("taken@example.com"));
        }

        @Test
        @DisplayName("returns false when email is not registered")
        void unknownEmail_returnsFalse() {
            when(userRepository.findByEmail("free@example.com")).thenReturn(null);

            assertFalse(service.isEmailTaken("free@example.com"));
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // signup()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("signup()")
    class Signup {

        @Test
        @DisplayName("creates a new user and returns their DTO when email is available")
        void newEmail_createsUserAndReturnsDto() {
            when(userRepository.findByEmail("new@example.com")).thenReturn(null);
            ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);

            UserDto result = service.signup(
                    "Dave", "Kim", "new@example.com", "pass123", "123 Main", "555-9999"
            );

            verify(userRepository).save(captor.capture());
            User saved = captor.getValue();

            assertNotNull(result);
            assertEquals("Dave", saved.getFirstName());
            assertEquals("Kim", saved.getLastName());
            assertEquals("new@example.com", saved.getEmail());
            assertEquals(UserRole.CUSTOMER, saved.getRole());
            assertEquals("123 Main", saved.getAddress());
            assertEquals("555-9999", saved.getPhone());
            assertTrue(BCrypt.checkpw("pass123", saved.getPasswordHash()),
                    "Stored password must be a BCrypt hash of the raw password");
        }

        @Test
        @DisplayName("returns null and never calls save() when email is already registered")
        void existingEmail_returnsNullAndDoesNotSave() {
            when(userRepository.findByEmail("dup@example.com"))
                    .thenReturn(buildUser(1, "X", "dup@example.com", UserRole.CUSTOMER));

            UserDto result = service.signup(
                    "Eve", "Fox", "dup@example.com", "pw", "addr", "phone"
            );

            assertNull(result);
            verify(userRepository, never()).save(any(User.class));
        }

        @Test
        @DisplayName("returned DTO fields match the persisted user data")
        void returnedDtoMatchesSavedUser() {
            when(userRepository.findByEmail("frank@example.com")).thenReturn(null);

            UserDto dto = service.signup(
                    "Frank", "Wu", "frank@example.com", "pw", "456 Oak", "777-0000"
            );

            assertNotNull(dto);
            assertEquals("Frank", dto.getFirstName());
            assertEquals("Wu", dto.getLastName());
            assertEquals("frank@example.com", dto.getEmail());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // getAllUsers()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("getAllUsers()")
    class GetAllUsers {

        @Test
        @DisplayName("returns empty list when no users exist")
        void empty_returnsEmpty() {
            when(userRepository.findAll()).thenReturn(List.of());
            assertTrue(service.getAllUsers().isEmpty());
        }

        @Test
        @DisplayName("returns a DTO for every user from the repository")
        void multipleUsers_returnsDtos() {
            when(userRepository.findAll()).thenReturn(List.of(
                    buildUser(1, "A", "a@a.com", UserRole.CUSTOMER),
                    buildUser(2, "B", "b@b.com", UserRole.ADMIN),
                    buildUser(3, "C", "c@c.com", UserRole.CUSTOMER)
            ));

            assertEquals(3, service.getAllUsers().size());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // getUserById()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("getUserById()")
    class GetUserById {

        @Test
        @DisplayName("returns mapped DTO when user exists")
        void found_returnsDto() {
            when(userRepository.findById(5))
                    .thenReturn(buildUser(5, "Gina", "gina@example.com", UserRole.CUSTOMER));

            UserDto dto = service.getUserById(5);

            assertNotNull(dto);
            assertEquals(5, dto.getId());
            assertEquals("Gina", dto.getFirstName());
        }

        @Test
        @DisplayName("returns null when user does not exist")
        void notFound_returnsNull() {
            when(userRepository.findById(999)).thenReturn(null);

            assertNull(service.getUserById(999));
        }

        @Test
        @DisplayName("attaches empty orders list when user has no orders")
        void noOrders_emptyOrdersList() {
            User user = buildUser(6, "H", "h@example.com", UserRole.CUSTOMER);
            when(userRepository.findById(6)).thenReturn(user);

            UserDto dto = service.getUserById(6);

            assertNotNull(dto);
            assertNotNull(dto.getOrders());
            assertTrue(dto.getOrders().isEmpty());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // updateProfile()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("updateProfile()")
    class UpdateProfile {

        @Test
        @DisplayName("mutates user fields and returns the refreshed DTO")
        void existingUser_updatesAndReturnsDto() {
            User user = buildUser(7, "OldFirst", "u@example.com", UserRole.CUSTOMER);
            when(userRepository.findById(7)).thenReturn(user);

            UserDto dto = service.updateProfile(7, "NewFirst", "NewLast", "999-1111", "New Addr");

            assertNotNull(dto);
            assertEquals("NewFirst", user.getFirstName());
            assertEquals("NewLast", user.getLastName());
            assertEquals("999-1111", user.getPhone());
            assertEquals("New Addr", user.getAddress());
        }

        @Test
        @DisplayName("returns null when user ID is not found")
        void notFound_returnsNull() {
            when(userRepository.findById(999)).thenReturn(null);

            assertNull(service.updateProfile(999, "A", "B", "C", "D"));
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // changePassword()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("changePassword()")
    class ChangePassword {

        @Test
        @DisplayName("returns true and updates the hash when old password is correct")
        void correctOldPassword_returnsTrue() {
            User user = buildUserWithPassword(8, "i@example.com", "oldPass");
            when(userRepository.findById(8)).thenReturn(user);

            boolean result = service.changePassword(8, "oldPass", "newPass");

            assertTrue(result);
            assertTrue(BCrypt.checkpw("newPass", user.getPasswordHash()),
                    "Hash must reflect the new password after a successful change");
        }

        @Test
        @DisplayName("returns false when old password is wrong")
        void wrongOldPassword_returnsFalse() {
            User user = buildUserWithPassword(9, "j@example.com", "correct");
            when(userRepository.findById(9)).thenReturn(user);

            assertFalse(service.changePassword(9, "wrong", "newPass"));
        }

        @Test
        @DisplayName("returns false when user is not found")
        void userNotFound_returnsFalse() {
            when(userRepository.findById(999)).thenReturn(null);

            assertFalse(service.changePassword(999, "any", "newPass"));
        }

        @Test
        @DisplayName("does not mutate the password hash on a failed attempt")
        void wrongPassword_hashUnchanged() {
            User user = buildUserWithPassword(10, "k@example.com", "myPassword");
            String originalHash = user.getPasswordHash();
            when(userRepository.findById(10)).thenReturn(user);

            service.changePassword(10, "badGuess", "newPass");

            assertEquals(originalHash, user.getPasswordHash(),
                    "Hash must remain unchanged on a failed attempt");
        }
    }
}