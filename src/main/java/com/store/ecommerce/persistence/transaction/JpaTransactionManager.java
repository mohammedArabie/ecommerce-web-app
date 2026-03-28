package com.store.ecommerce.persistence.transaction;

import com.store.ecommerce.persistence.ThreadLocalEntityManagerContext;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;

import java.util.function.Supplier;

public class JpaTransactionManager implements TransactionManager {
    private final EntityManagerFactory entityManagerFactory;

    public JpaTransactionManager(EntityManagerFactory entityManagerFactory) {
        this.entityManagerFactory = entityManagerFactory;
    }

    @Override
    public void execute(Runnable action) {
        EntityManager entityManager =
                entityManagerFactory.createEntityManager();
        EntityTransaction tx = entityManager.getTransaction();
        try {
            ThreadLocalEntityManagerContext.bind(entityManager);
            tx.begin();
            action.run();
            tx.commit();
        } catch (Exception e) {
            tx.rollback();
            throw (e);
        } finally {
            entityManager.close();
            ThreadLocalEntityManagerContext.unbind();
        }
    }

    @Override
    public <T> T execute(Supplier<T> action) {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        EntityTransaction tx = entityManager.getTransaction();
        try {
            ThreadLocalEntityManagerContext.bind(entityManager);
            tx.begin();
            T result = action.get();
            tx.commit();
            return result;
        } catch (Exception e) {
            tx.rollback();
            throw e;
        } finally {
            entityManager.close();
            ThreadLocalEntityManagerContext.unbind();
        }
    }

    @Override
    public <T> T executeReadOnly(Supplier<T> action) {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            ThreadLocalEntityManagerContext.bind(entityManager);
            return action.get();
        } finally {
            entityManager.close();
            ThreadLocalEntityManagerContext.unbind();
        }
    }
}
