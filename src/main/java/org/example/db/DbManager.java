package org.example.db;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;

public class DbManager {


    HikariDataSource dataSource;


    public DbManager() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:postgresql://localhost:5432/chatter");
        config.setUsername("postgres");
        config.setPassword("aceaa");
        config.setMaximumPoolSize(10);
        this.dataSource = new HikariDataSource(config);
        System.out.println("Database initialized");
    }

    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
}
