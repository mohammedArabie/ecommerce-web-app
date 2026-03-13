package com.store.ecommerce.repository.impl;

import com.store.ecommerce.repository.Repository;
import jakarta.persistence.EntityManager;

import java.util.List;

public abstract class JpaRepository<T, ID> implements Repository<T, ID> {
    protected final EntityManager entityManager;
    private final Class<T> entityClass;

    public JpaRepository(EntityManager entityManager, Class<T> entityClass) {
        this.entityManager = entityManager;
        this.entityClass = entityClass;
    }

    @Override
    public T save(T entity) {
        entityManager.persist(entity);
        return entity;
    }

    @Override
    public T findById(ID id) {
        return entityManager.find(entityClass, id);
    }

    @Override
    public boolean deleteById(ID id) {
        T entity = findById(id);

        if (entity == null) {
            return false;
        }

        entityManager.remove(entity);
        return true;
    }

    @Override
    public T update(T entity) {
        return entityManager.merge(entity);
    }

    @Override
    public List<T> findAll() {
        return entityManager.createQuery(
                        "SELECT e FROM " + entityClass.getSimpleName() + " e", entityClass)
                .getResultList();
    }
}
