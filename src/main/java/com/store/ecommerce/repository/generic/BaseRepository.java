package com.store.ecommerce.repository.generic;

import java.util.List;

 interface BaseRepository<T,ID> {
    void save(T t);
    T findById(ID id);
    T update(T t);
    void delete(T t);

}
