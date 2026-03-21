package com.store.ecommerce.context;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class AppConf implements ServletContextListener {
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        ApplicationContext.getInstance().shutdown();
    }

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ApplicationContext.getInstance().initialize();
    }
}
