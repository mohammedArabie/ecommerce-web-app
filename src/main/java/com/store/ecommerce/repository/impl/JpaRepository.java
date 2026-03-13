package com.store.ecommerce.repository.impl;

import com.store.ecommerce.persistence.EntityManagerContext;
import com.store.ecommerce.repository.Repository;
import jakarta.persistence.EntityManager;

import java.util.List;

public abstract class JpaRepository<T, ID> implements Repository<T, ID> {
    private final EntityManagerContext entityManagerContext;
    private final Class<T> entityClass;

    public JpaRepository(EntityManagerContext entityManagerContext, Class<T> entityClass) {
        this.entityManagerContext = entityManagerContext;
        this.entityClass = entityClass;
    }

    protected EntityManager em() {
        return entityManagerContext.get();
    }
    @Override
    public T save(T entity) {
        em().persist(entity);
        return entity;
    }

    @Override
    public T findById(ID id) {
        return em().find(entityClass, id);
    }

    @Override
    public boolean deleteById(ID id) {
        T entity = findById(id);

        if (entity == null) {
            return false;
        }

        em().remove(entity);
        return true;
    }

    @Override
    public T update(T entity) {
        return em().merge(entity);
    }

    @Override
    public List<T> findAll() {
        return em().createQuery(
                        "SELECT e FROM " + entityClass.getSimpleName() + " e", entityClass)
                .getResultList();
    }
}
