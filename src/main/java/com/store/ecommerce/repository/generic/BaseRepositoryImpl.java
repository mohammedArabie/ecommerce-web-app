package com.store.ecommerce.repository.generic;

import jakarta.persistence.EntityManager;

import java.util.ArrayList;
import java.util.List;

public abstract class BaseRepositoryImpl<T ,ID> implements BaseRepository<T ,ID>{
    protected EntityManager em;
    private Class<T>entityClass;

    public BaseRepositoryImpl(EntityManager em, Class<T> entityClass) {
        this.em = em;
        this.entityClass = entityClass;
    }

    @Override
    public void save(T t){
        em.persist(t);
    }

    @Override
    public  T findById(ID id){
        return em.find(entityClass ,id);
    }

    @Override
    public T update(T t){
        return em.merge(t);
    }

    @Override
    public void delete(T t){
        em.remove(t);
    }
}
