package com.jcaa.usersmanagement.infrastructure.adapter.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
  
  private static final String DEFAULT_LOCAL_URL = "jdbc:mysql://localhost:3306/cea_examenes_academicos";
    private static final String DEFAULT_LOCAL_USER = "SharollV";
    private static final String DEFAULT_LOCAL_PASSWORD = "Sharoll";

    public static Connection getConnection() throws SQLException {
        String url = System.getenv("DB_URL");
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        return DriverManager.getConnection(
                (url != null && !url.isBlank()) ? url : DEFAULT_LOCAL_URL,
                (user != null && !user.isBlank()) ? user : DEFAULT_LOCAL_USER,
                (password != null && !password.isBlank()) ? password : DEFAULT_LOCAL_PASSWORD
        );
    }

    public static Connection getLocalConnection() throws SQLException {
        String url = System.getenv("LOCAL_DB_URL");
        String user = System.getenv("LOCAL_DB_USER");
        String password = System.getenv("LOCAL_DB_PASSWORD");

        return DriverManager.getConnection(
                (url != null && !url.isBlank()) ? url : DEFAULT_LOCAL_URL,
                (user != null && !user.isBlank()) ? user : DEFAULT_LOCAL_USER,
                (password != null && !password.isBlank()) ? password : DEFAULT_LOCAL_PASSWORD
        );
    }

    public static Connection getAivenConnection() throws SQLException {
        String url = System.getenv("AIVEN_DB_URL");
        String user = System.getenv("AIVEN_DB_USER");
        String password = System.getenv("AIVEN_DB_PASSWORD");

        if (url == null || url.isBlank() || user == null || user.isBlank() || password == null || password.isBlank()) {
            throw new SQLException("Faltan variables de entorno de Aiven (AIVEN_DB_URL, AIVEN_DB_USER, AIVEN_DB_PASSWORD)");
        }

        return DriverManager.getConnection(url, user, password);
    }
}
