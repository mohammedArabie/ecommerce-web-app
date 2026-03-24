package com.store.ecommerce.context;

import com.google.gson.Gson;
import com.store.ecommerce.persistence.*;
import com.store.ecommerce.persistence.provider.EntityManagerFactoryProvider;
import com.store.ecommerce.persistence.transaction.*;
import com.store.ecommerce.repository.*;
import com.store.ecommerce.repository.impl.*;
import com.store.ecommerce.service.CartService;
import com.store.ecommerce.service.OrderService;
import com.store.ecommerce.service.ProductService;
import com.store.ecommerce.service.UserService;
import com.store.ecommerce.service.impl.CartServiceImpl;
import com.store.ecommerce.service.impl.OrderServiceImpl;
import com.store.ecommerce.service.impl.ProductServiceImpl;
import com.store.ecommerce.service.impl.UserServiceImpl;
import com.store.ecommerce.service.impl.*;
import com.store.ecommerce.service.*;

import jakarta.persistence.EntityManagerFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ApplicationContext {
    private static volatile ApplicationContext Instance;

    private final Map<Class<?>, Object> diContainer = new ConcurrentHashMap<>();

    private boolean isInitialized = false;

    private ApplicationContext() {
    }

    public synchronized  void initialize(){
        if(isInitialized)
            return;
        EntityManagerFactory factoryProvider = EntityManagerFactoryProvider
                .getInstance()
                .getEntityManagerFactory();

        TransactionManager transactionManager = new JpaTransactionManager(factoryProvider);
        EntityManagerContext entityManagerContext = new ThreadLocalEntityManagerContext();
        Gson gson = new Gson();

        diContainer.put(TransactionManager.class, transactionManager);
        diContainer.put(EntityManagerContext.class, entityManagerContext);
        diContainer.put(Gson.class, gson);

        CartItemRepository cartItemRepository = new CartItemRepositoryImpl(entityManagerContext);
        CategoryRepository categoryRepository = new CategoryRepositoryImpl(entityManagerContext);
        OrderRepository orderRepository = new OrderRepositoryImpl(entityManagerContext);
        ProductRepository productRepository = new ProductRepositoryImpl(entityManagerContext);
        UserRepository userRepository = new UserRepositoryImpl(entityManagerContext);

        diContainer.put(CategoryRepository.class, categoryRepository);
        diContainer.put(CartItemRepository.class, cartItemRepository);
        diContainer.put(OrderRepository.class, orderRepository);
        diContainer.put(ProductRepository.class, productRepository);
        diContainer.put(UserRepository.class, userRepository);

        UserService userService = new UserServiceImpl(userRepository, transactionManager);
        ProductService productService = new ProductServiceImpl(productRepository, transactionManager);
        CartService cartService = new CartServiceImpl(cartItemRepository, productRepository,
                userRepository, transactionManager);
        OrderService orderService = new OrderServiceImpl(orderRepository, cartItemRepository, userRepository, transactionManager);
        CategoryService categoryService = new CategoryServiceImpl(categoryRepository, transactionManager);
        DashboardService dashboardService = new DashboardServiceImpl(orderRepository,userRepository,transactionManager);
        diContainer.put(UserService.class, userService);
        diContainer.put(ProductService.class, productService);
        diContainer.put(OrderService.class, orderService);
        diContainer.put(CartService.class, cartService);
        diContainer.put(CategoryService.class, categoryService);
        diContainer.put(DashboardService.class, dashboardService);
        isInitialized = true;
    }

    public synchronized void shutdown() {
        try {
            EntityManagerFactory factory = EntityManagerFactoryProvider.getInstance().getEntityManagerFactory();
            if (factory != null && factory.isOpen()) {
                factory.close();
                System.out.println("Hibernate EntityManagerFactory closed safely.");
            }
        } catch (Exception e) {
            System.err.println("Error closing EntityManagerFactory: " + e.getMessage());
        }

        try {
            com.mysql.cj.jdbc.AbandonedConnectionCleanupThread.checkedShutdown();
            System.out.println("MySQL connection cleanup thread stopped safely.");
        } catch (Exception e) {
            System.err.println("Error shutting down MySQL thread: " + e.getMessage());
        }

        diContainer.clear();
        isInitialized = false;
    }

    public static ApplicationContext getInstance() {
        if (Instance == null) {
            synchronized (ApplicationContext.class) {
                if (Instance == null) {
                    Instance = new ApplicationContext();
                }
            }
        }
        return Instance;
    }

    public <T> T getBean(Class<T> T) {
        if (!isInitialized) throw new RuntimeException("ApplicationContext need to be initialized first");
        Object obj = diContainer.get(T);
        if (obj == null) {
            throw new RuntimeException("wrong class");
        }
        return T.cast(obj);
    }
}