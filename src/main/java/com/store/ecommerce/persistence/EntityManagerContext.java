package com.store.ecommerce.persistence;

import jakarta.persistence.EntityManager;

public interface EntityManagerContext {
    EntityManager get();
}