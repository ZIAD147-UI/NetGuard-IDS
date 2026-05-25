/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.netguard.db;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Manages PostgreSQL connection using app.properties.
 */
public class DatabaseConnection {

    private static DatabaseConnection instance;
    private Connection connection;

    private String host;
    private String port;
    private String name;
    private String user;
    private String password;

    private DatabaseConnection() {
        loadProperties();
    }

    public static DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    private void loadProperties() {
        try (InputStream is = getClass()
                .getResourceAsStream("/app.properties")) {
            Properties props = new Properties();
            props.load(is);
            host     = props.getProperty("db.host");
            port     = props.getProperty("db.port");
            name     = props.getProperty("db.name");
            user     = props.getProperty("db.user");
            password = props.getProperty("db.password");
        } catch (IOException e) {
            System.err.println("[DB] Failed to load properties: " + e.getMessage());
        }
    }

    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            String url = "jdbc:postgresql://" + host + ":" + port + "/" + name;
            connection  = DriverManager.getConnection(url, user, password);
            System.out.println("[DB] Connected to " + name);
        }
        return connection;
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("[DB] Error closing: " + e.getMessage());
        }
    }
}