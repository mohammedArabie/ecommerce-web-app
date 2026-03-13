package com.store.ecommerce.repository.impl;

import com.store.ecommerce.persistence.EntityManagerContext;
import com.store.ecommerce.repository.FullRepository;
import jakarta.persistence.EntityManager;
import java.util.List;

public abstract class FullRepositoryImpl<T,ID> extends JpaRepository<T, ID>
        implements FullRepository<T,ID> {

    public FullRepositoryImpl(EntityManagerContext entityManagerContext, Class<T> entityClass) {
        super(entityManagerContext, entityClass);
    }

    @Override
    public List<T> findAll() {
        return em().createQuery(
                        "SELECT e FROM " + entityClass.getSimpleName() + " e", entityClass)
                .getResultList();
    }
}