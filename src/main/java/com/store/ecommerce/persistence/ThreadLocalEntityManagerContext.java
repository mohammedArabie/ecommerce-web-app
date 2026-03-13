package com.store.ecommerce.persistence;

import jakarta.persistence.EntityManager;

public class ThreadLocalEntityManagerContext implements EntityManagerContext {
    private static final ThreadLocal<EntityManager> CONTEXT = new ThreadLocal<>();

    public static void bind(EntityManager em) {
        CONTEXT.set(em);
    }

    public static void unbind() {
        CONTEXT.remove();
    }

    @Override
    public EntityManager get() {
        EntityManager entityManager = CONTEXT.get();
        if (entityManager == null) {
            throw new IllegalStateException("No EntityManager found! Are you running inside a TransactionManager.execute() block?");
        }
        return entityManager;
    }
}