package com.store.ecommerce.repository;

import java.util.List;

public interface FullRepository<T, ID> extends Repository<T, ID> {
    List<T> findAll();
}
