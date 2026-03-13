package com.store.ecommerce.persistence.transaction;

public interface TransactionManager {
    void execute(Runnable runnable);
}
