package com.store.ecommerce.persistence.provider;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class EntityManagerFactoryProvider {

    private final EntityManagerFactory entityManagerFactory;
    private static EntityManagerFactoryProvider INSTANCE;

    private EntityManagerFactoryProvider() {
        entityManagerFactory = Persistence.createEntityManagerFactory("ecommercePU");
    }

    public static EntityManagerFactoryProvider getInstance() {
        if (INSTANCE == null) {
            synchronized (EntityManagerFactoryProvider.class) {
                if (INSTANCE == null) {
                    INSTANCE = new EntityManagerFactoryProvider();
                }
            }
        }
        return INSTANCE;
    }

    public EntityManagerFactory getEntityManagerFactory() {
        return entityManagerFactory;
    }
}
