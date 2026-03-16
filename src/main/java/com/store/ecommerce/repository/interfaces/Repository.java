package com.store.ecommerce.repository.interfaces;

public interface Repository<T, ID> {
    T save(T entity);

    T findById(ID id);

    boolean deleteById(ID id);

    T update(T entity);

}