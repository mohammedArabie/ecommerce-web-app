package com.store.ecommerce.repository.interfaces;

import com.store.ecommerce.entity.Users;
import com.store.ecommerce.entity.enums.Role;

import java.util.List;

public interface UsersRepository extends Repository<Users,Integer> , FullRepository<Users> {
     Users findByEmail(String email);
     List<Users> findByRole(Role role);


}
