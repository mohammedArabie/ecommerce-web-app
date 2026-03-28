package com.store.ecommerce.persistence.transaction;

import java.util.function.Supplier;

public interface TransactionManager {
    void execute(Runnable action);

    <T> T execute(Supplier<T> action);

    <T> T executeReadOnly(Supplier<T> supplier);
}
