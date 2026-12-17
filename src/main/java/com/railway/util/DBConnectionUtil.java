package com.railway.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Thread-safe Database Connection Utility using HikariCP Connection Pooling.
 * Provides high-performance JDBC connections for enterprise Railway Freight System.
 */
public class DBConnectionUtil {

    private static final Logger logger = LoggerFactory.getLogger(DBConnectionUtil.class);
    private static volatile HikariDataSource dataSource;

    private static synchronized void initDataSource() {
        if (dataSource != null && !dataSource.isClosed()) {
            return;
        }
        try {
            Properties props = new Properties();
            try (InputStream input = DBConnectionUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
                if (input == null) {
                    throw new RuntimeException("Unable to locate db.properties on classpath.");
                }
                props.load(input);
            }

            HikariConfig config = new HikariConfig();
            config.setDriverClassName(props.getProperty("db.driver", "com.mysql.cj.jdbc.Driver"));
            config.setJdbcUrl(props.getProperty("db.url"));
            config.setUsername(props.getProperty("db.username"));
            config.setPassword(props.getProperty("db.password"));

            // Pool settings
            config.setMaximumPoolSize(Integer.parseInt(props.getProperty("db.pool.maximumPoolSize", "10")));
            config.setMinimumIdle(Integer.parseInt(props.getProperty("db.pool.minimumIdle", "2")));
            config.setIdleTimeout(Long.parseLong(props.getProperty("db.pool.idleTimeout", "30000")));
            config.setConnectionTimeout(Long.parseLong(props.getProperty("db.pool.connectionTimeout", "20000")));
            config.setMaxLifetime(Long.parseLong(props.getProperty("db.pool.maxLifetime", "1800000")));
            config.setPoolName(props.getProperty("db.pool.poolName", "RailwayFreightPool"));

            // MySQL specific performance optimizations
            config.addDataSourceProperty("cachePrepStmts", "true");
            config.addDataSourceProperty("prepStmtCacheSize", "250");
            config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
            config.addDataSourceProperty("useServerPrepStmts", "true");

            dataSource = new HikariDataSource(config);
            logger.info("HikariCP Database connection pool initialized successfully for railway_freight_db.");

        } catch (IOException e) {
            logger.error("Failed to read db.properties: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to initialize database configuration: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Error creating HikariCP DataSource: {}", e.getMessage(), e);
            throw new RuntimeException("Database pool initialization failed: " + e.getMessage(), e);
        }
    }

    private DBConnectionUtil() {
        // Prevent instantiation
    }

    /**
     * Obtains an active connection from the HikariCP connection pool.
     * Re-initializes pool lazily if closed.
     *
     * @return Connection active database connection
     * @throws SQLException if a connection cannot be acquired
     */
    public static Connection getConnection() throws SQLException {
        if (dataSource == null || dataSource.isClosed()) {
            initDataSource();
        }
        return dataSource.getConnection();
    }

    /**
     * Gracefully closes the HikariCP connection pool on application shutdown.
     */
    public static synchronized void closePool() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            logger.info("HikariCP Database connection pool has been closed.");
        }
    }

    /**
     * Diagnostic helper method to verify database connectivity and log metadata.
     *
     * @return true if connection is successful, false otherwise
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            if (conn != null && !conn.isClosed()) {
                DatabaseMetaData meta = conn.getMetaData();
                logger.info("Connected to database: {} version: {}", 
                        meta.getDatabaseProductName(), meta.getDatabaseProductVersion());
                return true;
            }
        } catch (SQLException e) {
            logger.error("Database connection test failed: {}", e.getMessage(), e);
        }
        return false;
    }
}
