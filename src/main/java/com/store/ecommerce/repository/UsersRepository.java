package com.store.ecommerce.repository;

import com.store.ecommerce.entity.User;
import com.store.ecommerce.entity.enums.Role;

import java.util.List;

public interface UsersRepository extends FullRepository<User, Integer> {
    User findByEmail(String email);

    List<User> findByRole(Role role);
}
