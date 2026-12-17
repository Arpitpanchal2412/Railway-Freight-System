package com.railway.util;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Application Lifecycle Listener.
 * Manages database pool lifecycle on web application startup and shutdown.
 */
@WebListener
public class AppContextListener implements ServletContextListener {

    private static final Logger logger = LoggerFactory.getLogger(AppContextListener.class);

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        logger.info("Railway Freight System is initializing context...");
        boolean connected = DBConnectionUtil.testConnection();
        if (connected) {
            logger.info("Railway Freight System database connectivity verified successfully.");
        } else {
            logger.error("WARNING: Railway Freight System database connectivity could not be established!");
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        logger.info("Railway Freight System is shutting down context. Releasing database pool...");
        DBConnectionUtil.closePool();
        logger.info("Railway Freight System database resources successfully released.");
    }
}
