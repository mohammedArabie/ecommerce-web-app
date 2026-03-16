package com.store.ecommerce.repository.interfaces;

import java.util.List;

public interface FullRepository<T>{
    List<T> findAll();
}
