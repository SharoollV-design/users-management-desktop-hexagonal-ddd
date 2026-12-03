package com.jcaa.usersmanagement.infrastructure.adapter.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
  
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/cea_examenes_academicos";
    private static final String DEFAULT_USER = "SharollV";
    private static final String DEFAULT_PASSWORD = "Sharoll";

    public static Connection getConnection() throws SQLException {
        String url = System.getenv("DB_URL");
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        return DriverManager.getConnection(
                (url != null && !url.isBlank()) ? url : DEFAULT_URL,
                (user != null && !user.isBlank()) ? user : DEFAULT_USER,
                (password != null && !password.isBlank()) ? password : DEFAULT_PASSWORD
        );
    }
}
