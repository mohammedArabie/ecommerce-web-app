package com.store.ecommerce.context;

import com.store.ecommerce.entity.User;
import com.store.ecommerce.persistence.EntityManagerContext;
import com.store.ecommerce.persistence.ThreadLocalEntityManagerContext;
import com.store.ecommerce.persistence.provider.EntityManagerFactoryProvider;
import com.store.ecommerce.persistence.transaction.JpaTransactionManager;
import com.store.ecommerce.persistence.transaction.TransactionManager;
import com.store.ecommerce.repository.*;
import com.store.ecommerce.repository.impl.*;
import jakarta.persistence.EntityManagerFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ApplicationContext {
    private static volatile ApplicationContext Instance;

    private final Map<Class<?>, Object>  diContainer = new ConcurrentHashMap<>();

    private ApplicationContext(){
        EntityManagerFactory factoryProvider = EntityManagerFactoryProvider
                .getInstance()
                .getEntityManagerFactory();

        TransactionManager transactionManager = new JpaTransactionManager(factoryProvider);
        EntityManagerContext entityManagerContext = new ThreadLocalEntityManagerContext();

        diContainer.put(TransactionManager.class, transactionManager);
        diContainer.put(EntityManagerContext.class, entityManagerContext);

        CartItemRepository cartItemRepository = new CartItemRepositoryImpl(entityManagerContext);
        CategoryRepository categoryRepository = new CategoryRepositoryImpl(entityManagerContext);
        OrderRepository orderRepository = new OrderRepositoryImpl(entityManagerContext);
        ProductRepository productRepository = new ProductRepositoryImpl(entityManagerContext);
        UsersRepository usersRepository = new UserRepositoryImpl(entityManagerContext, User.class);

        diContainer.put(CategoryRepository.class, categoryRepository);
        diContainer.put(CartItemRepository.class, cartItemRepository);
        diContainer.put(OrderRepository.class, orderRepository);
        diContainer.put(ProductRepository.class, productRepository);
        diContainer.put(UsersRepository.class, usersRepository);
    }

    public static ApplicationContext getInstance(){
        if(Instance == null){
            synchronized (ApplicationContext.class){
                if(Instance == null){
                    Instance = new ApplicationContext();
                }
            }
        }
        return Instance;
    }

    public <T> T getBean(Class<T> T){
        Object obj = diContainer.get(T);
        if(obj == null){
            throw new RuntimeException("wrong class");
        }
        return T.cast(obj);
    }
}
