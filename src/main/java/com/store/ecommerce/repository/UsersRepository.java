package com.store.ecommerce.repository;

import com.store.ecommerce.entity.Users;
import com.store.ecommerce.entity.enums.Role;

import java.util.List;

public interface UsersRepository extends FullRepository<Users ,Integer> {
     Users findByEmail(String email);
     List<Users> findByRole(Role role);
}
