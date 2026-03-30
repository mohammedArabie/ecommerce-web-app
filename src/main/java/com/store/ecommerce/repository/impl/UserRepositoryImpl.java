package com.store.ecommerce.repository.impl;

import com.store.ecommerce.entity.User;
import com.store.ecommerce.entity.enums.UserRole;
import com.store.ecommerce.persistence.EntityManagerContext;
import com.store.ecommerce.repository.UserRepository;

import java.util.List;

public class UserRepositoryImpl extends FullRepositoryImpl<User, Integer>
        implements UserRepository {

    public UserRepositoryImpl(EntityManagerContext entityManagerContext) {
        super(entityManagerContext, User.class);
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
    public List<User> findByRole(UserRole userRole) {
        return em().createQuery("select u from User u where u.userRole = :role", User.class)
                .setParameter("role", userRole)
                .getResultList();
    }

    @Override
    public Long countAllUsers() {
        String jpql = "SELECT COUNT(u) FROM User u";
        return em().createQuery(jpql, Long.class).getSingleResult();
    }
}