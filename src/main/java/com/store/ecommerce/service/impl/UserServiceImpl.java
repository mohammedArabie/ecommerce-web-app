package com.store.ecommerce.service.impl;

import com.store.ecommerce.dto.OrderDto;
import com.store.ecommerce.dto.UserDto;
import com.store.ecommerce.entity.User;
import com.store.ecommerce.entity.enums.UserRole;
import com.store.ecommerce.persistence.transaction.TransactionManager;
import com.store.ecommerce.repository.UserRepository;
import com.store.ecommerce.service.UserService;
import org.mindrot.jbcrypt.BCrypt;

import java.util.ArrayList;
import java.util.List;

public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final TransactionManager transactionManager;

    public UserServiceImpl(UserRepository userRepository, TransactionManager transactionManager) {
        this.userRepository = userRepository;
        this.transactionManager = transactionManager;
    }

    @Override
    public UserDto login(String email, String password) {
        return transactionManager.executeReadOnly(() -> {
            User user = userRepository.findByEmail(email);
            if (user != null) {
                String hashedPass = user.getPasswordHash();
                if (BCrypt.checkpw(password, hashedPass)) {
                    return toUserDto(user);
                }
            }
            return null;
        });
    }

    @Override
    public boolean isEmailTaken(String email) {
        return transactionManager.executeReadOnly(() -> {
            User user = userRepository.findByEmail(email);
            if (user == null) return false;
            else return true;
        });
    }

    @Override
    public UserDto signup(String firstName, String lastName, String email, String pass, String address, String phone) {
        User user = new User();
        transactionManager.execute(() -> {
            if (userRepository.findByEmail(email) != null) return;
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setEmail(email);
            user.setPasswordHash(BCrypt.hashpw(pass, BCrypt.gensalt()));
            user.setAddress(address);
            user.setPhone(phone);
            user.setRole(UserRole.CUSTOMER);
            userRepository.save(user);
        });
        if (user.getFirstName() == null) return null;
        return toUserDto(user);
    }

    @Override
    public List<UserDto> getAllUsers() {
        return transactionManager.executeReadOnly(() -> {
            List<User> users = userRepository.findAll();

            return users.stream()
                    .map(UserServiceImpl::toUserDto)
                    .toList();
        });
    }

    @Override
    public void updateUserRole(int userId, UserRole newRole) {
        transactionManager.execute(() -> {
            User user = userRepository.findById(userId);
            if (user == null) {
                throw new RuntimeException("User not found with ID: " + userId);
            }
            user.setRole(newRole);
            userRepository.update(user);
        });
    }

    @Override
    public UserDto getUserById(Integer id) {
        return transactionManager.executeReadOnly(() -> {
            User user = userRepository.findById(id);
            if (user == null) return null;
            UserDto dto = UserServiceImpl.toUserDto(user);

            if (user.getOrders() != null) {
                List<OrderDto> orderDtos = user.getOrders().stream()
                        .map(order -> new OrderDto(
                                order.getId(),
                                null,
                                order.getTotalAmount(),
                                order.getStatus(),
                                order.getCreatedAt(),
                                new ArrayList<>()
                        ))
                        .toList();
                dto.setOrders(orderDtos);
            }

            return dto;
        });
    }

    @Override
    public UserDto updateProfile(Integer userId, String firstName, String lastName,
                                 String phone, String address) {
        transactionManager.execute(() -> {
            User user = userRepository.findById(userId);
            if (user == null) return;

            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setPhone(phone);
            user.setAddress(address);
        });

        return transactionManager.executeReadOnly(() -> {
            User user = userRepository.findById(userId);
            return user != null ? toUserDto(user) : null;
        });
    }

    @Override
    public boolean changePassword(Integer userId, String oldPassword, String newPassword) {
        boolean[] success = {false};

        transactionManager.execute(() -> {
            User user = userRepository.findById(userId);
            if (user == null) return;

            if (!BCrypt.checkpw(oldPassword, user.getPasswordHash())) return;

            user.setPasswordHash(BCrypt.hashpw(newPassword, BCrypt.gensalt()));
            success[0] = true;
        });

        return success[0];
    }

    public static UserDto toUserDto(User entity) {
        return new UserDto(
                entity.getFirstName(),
                entity.getLastName(),
                entity.getAddress(),
                entity.getPhone(),
                entity.getRole(),
                entity.getUserId(),
                entity.getCreatedAt(),
                entity.getEmail()
        );
    }
}
