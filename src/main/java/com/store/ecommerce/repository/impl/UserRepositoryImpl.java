package com.store.ecommerce.repository.impl;

import com.store.ecommerce.entity.Users;
import com.store.ecommerce.entity.enums.Role;
import com.store.ecommerce.persistence.EntityManagerContext;
import com.store.ecommerce.repository.UsersRepository;
import jakarta.persistence.EntityManager;

import java.util.List;

public class UserRepositoryImpl extends FullRepositoryImpl<Users,Integer>
implements UsersRepository  {

    public UserRepositoryImpl(EntityManagerContext entityManagerContext, Class<Users> entityClass) {
        super(entityManagerContext, entityClass);
    }

    @Override
    public Users findByEmail(String email) {
        return em().createQuery("SELECT u FROM Users u WHERE u.email = :email",Users.class)
                .setParameter("email",email)
                .getSingleResult();

    }

    @Override
    public List<Users> findByRole(Role role) {
        return em().createQuery("select u from Users u where u.role = :role",Users.class)
                .setParameter("role",role)
                .getResultList();
    }
}
