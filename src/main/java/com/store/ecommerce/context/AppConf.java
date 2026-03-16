package com.store.ecommerce.context;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

public class AppConf implements ServletContextListener {
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        ApplicationContext.getInstance().initialize();
    }

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ApplicationContext.getInstance().shutdown();
    }
}
