package com.store.ecommerce.repository;

import java.util.List;

public interface Repository<T, ID> {
    T save(T entity);

    T findById(ID id);

    boolean deleteById(ID id);

    T update(T entity);

    List<T> findAll();
}
