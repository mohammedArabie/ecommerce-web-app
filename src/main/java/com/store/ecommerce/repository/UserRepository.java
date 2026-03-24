package com.store.ecommerce.repository;

import com.store.ecommerce.entity.User;
import com.store.ecommerce.entity.enums.UserRole;

import java.util.List;

public interface UserRepository extends FullRepository<User, Integer> {
    User findByEmail(String email);

    List<User> findByRole(UserRole userRole);

    Long countAllUsers();
}
