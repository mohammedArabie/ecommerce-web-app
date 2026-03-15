package com.store.ecommerce.repository.impl;

import com.store.ecommerce.entity.User;
import com.store.ecommerce.entity.enums.Role;
import com.store.ecommerce.persistence.EntityManagerContext;
import com.store.ecommerce.repository.UsersRepository;

import java.util.List;

public class UserRepositoryImpl extends FullRepositoryImpl<User, Integer>
        implements UsersRepository {

    public UserRepositoryImpl(EntityManagerContext entityManagerContext, Class<User> entityClass) {
        super(entityManagerContext, entityClass);
    }

    @Override
    public User findByEmail(String email) {
        return em().createQuery("SELECT u FROM User u WHERE u.email = :email", User.class)
                .setParameter("email", email)
                .getResultStream()
                .findFirst()
                .orElse(null);

    }

    @Override
    public List<User> findByRole(Role role) {
        return em().createQuery("select u from User u where u.role = :role", User.class)
                .setParameter("role", role)
                .getResultList();
    }
}
